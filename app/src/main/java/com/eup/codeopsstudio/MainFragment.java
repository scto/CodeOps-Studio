/*************************************************************************
 * This file is part of CodeOps Studio.
 * CodeOps Studio - Code anywhere anytime
 * https://github.com/euptron/CodeOps-Studio
 * Copyright (C) 2024-2025 EUP
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see https://www.gnu.org/licenses/
 *
 * If you have more questions, feel free to message EUP if you have any
 * questions or need additional information. Email: etido.up@gmail.com
 *************************************************************************/

package com.eup.codeopsstudio;

import static com.eup.codeopsstudio.common.Constants.SharedPreferenceKeys;
import static com.eup.codeopsstudio.common.models.MetaDocument.MimeType.*;

import android.content.SharedPreferences;
import android.graphics.drawable.InsetDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.util.Pair;
import androidx.core.view.GravityCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import com.eup.codeopsstudio.models.user.User;
import com.eup.codeopsstudio.viewmodel.FileViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.eup.codeopsstudio.common.Constants;
import com.eup.codeopsstudio.common.util.Archive;
import com.eup.codeopsstudio.common.util.FileUtil;
import com.eup.codeopsstudio.common.util.PreferencesUtils;
import com.eup.codeopsstudio.common.util.SDKUtil;
import com.eup.codeopsstudio.common.util.SDKUtil.API;
import com.eup.codeopsstudio.databinding.FragmentMainBinding;
import com.eup.codeopsstudio.domain.events.CurrentPaneEvent;
import com.eup.codeopsstudio.models.logger.Logger;
import com.eup.codeopsstudio.observers.ContextualLifecycleObserver;
import com.eup.codeopsstudio.pane.Pane;
import com.eup.codeopsstudio.res.R;
import com.eup.codeopsstudio.res.databinding.LayoutDialogTextInputBinding;
import com.eup.codeopsstudio.ui.AllowChildInterceptDrawerLayout;
import com.eup.codeopsstudio.ui.editor.code.CodeEditorPane;
import com.eup.codeopsstudio.ui.editor.panes.WebViewPane;
import com.eup.codeopsstudio.domain.events.EditorModificationEvent;
import com.eup.codeopsstudio.util.Wizard;
import com.eup.codeopsstudio.util.BaseUtil;
import com.eup.codeopsstudio.viewmodel.MainViewModel;
import java.io.File;
import java.io.IOException;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import androidx.activity.result.ActivityResultRegistry;

/**
 * Foundational ui
 *
 * <p>TODO:
 * <li>Copy main fraent of old westidop
 *
 * @see androidx.fragment.app.Fragment
 * @author EUP
 */
public class MainFragment extends Fragment
    implements SharedPreferences.OnSharedPreferenceChangeListener, MenuProvider {

  private static final String LOG_TAG = "CoreUI";
  private static final int MENU_ICON_MARGIN = 8;
  public static final String TAG = MainFragment.class.getSimpleName();

  private FragmentMainBinding binding;
  private CoordinatorLayout mainLayout;
  private View rootView;
  private Logger logger;
  private MainViewModel mMainViewModel;
  private Wizard wizard;
  private ContextualLifecycleObserver lifeCycleObserver;
  private Pair<Integer, Pane> currentPanePair = Pair.create(-1, null);
  private OnBackPressedCallback onBackPressedCallback;
  private FileViewModel fileViewModel;

  @VisibleForTesting
  public static MainFragment newInstance() {
    return new MainFragment();
  }

  public static MainFragment newInstance(@NonNull Bundle arg) {
    final var fragment = new MainFragment();
    fragment.setArguments(arg);
    return fragment;
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    wizard = new Wizard(requireContext());
    logger = new Logger(Logger.LogClass.IDE);

    mMainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
    fileViewModel = new ViewModelProvider(requireActivity()).get(FileViewModel.class);

    final ActivityResultRegistry resultRegistry = requireActivity().getActivityResultRegistry();
    lifeCycleObserver =
        new ContextualLifecycleObserver(getContext(), resultRegistry, getActivity());
    getLifecycle().addObserver(lifeCycleObserver);
  }

  @Nullable
  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    binding = FragmentMainBinding.inflate(inflater, container, false);
    rootView = binding.getRoot();
    ((AppCompatActivity) requireActivity()).setSupportActionBar(binding.toolbar);
    binding.toolbar.setNavigationIcon(R.drawable.ic_menu);
    return rootView;
  }

  @Override
  @MainThread
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    logger.attach(requireActivity());
    getActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    ((MainActivity) getActivity()).ensureStoragePermissionGranted();

    if (PreferencesUtils.canShareAnynomousStatistics()) User.registerSession();

    if (((MainActivity) getActivity()).isStoragePermissionGranted()) checkPlugins();

    mMainViewModel.getToolbarTitle().observe(getViewLifecycleOwner(), binding.toolbar::setTitle);
    mMainViewModel
        .getToolbarSubTitle()
        .observe(getViewLifecycleOwner(), binding.toolbar::setSubtitle);

    onBackPressedCallback =
        new OnBackPressedCallback(/* enabled= */ false) {
          @Override
          public void handleOnBackPressed() {
            var webViewPane = getSelectedWebViewPane();
            if (webViewPane != null && webViewPane.getWebView().canGoBack()) {
              webViewPane.getWebView().goBack();
              return;
            }
            if (rootView instanceof AllowChildInterceptDrawerLayout) {
              if (mMainViewModel.getDrawerState().getValue()) {
                mMainViewModel.setDrawerState(false);
              } else {
                // TODO: show exit dialog
              }
            }
          }
        };

    getActivity().getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);

    if (savedInstanceState != null) {
      restoreViewState(savedInstanceState);
    }

    if (rootView instanceof AllowChildInterceptDrawerLayout) {
      var drawerLayout = (AllowChildInterceptDrawerLayout) rootView;

      mainLayout = (CoordinatorLayout) binding.mainLayout;
      mMainViewModel.setDrawerInstance(true);

      mMainViewModel
          .getDrawerState()
          .observe(
              getViewLifecycleOwner(),
              isOpen -> {
                if (isOpen) {
                  drawerLayout.openDrawer(binding.navView);
                } else {
                  drawerLayout.closeDrawer(binding.navView);
                }
              });

      binding.toolbar.setNavigationOnClickListener(
          v -> {
            if (rootView instanceof AllowChildInterceptDrawerLayout) {
              if (drawerLayout.isDrawerOpen(binding.navView)) {
                mMainViewModel.setDrawerState(false);
              } else if (!drawerLayout.isDrawerOpen(binding.navView)) {
                mMainViewModel.setDrawerState(true);
              }
            }
          });

      drawerLayout.addDrawerListener(
          new AllowChildInterceptDrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {
              // float translationX = drawerView.getWidth() * slideOffset * 0.3f;
              float translation = drawerView.getWidth() * slideOffset;
              mainLayout.setTranslationX(translation);
            }

            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
              onBackPressedCallback.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
              onBackPressedCallback.setEnabled(false);
            }
          });
    } else {
      // Device with large screens do not use the AllowChildInterceptDrawerLayout
      mMainViewModel.setDrawerInstance(false);
      binding.toolbar.setNavigationIcon(null);
    }

    BaseUtil.registerSoftInputChangedListener(requireActivity(), __ -> invalidateMenu());

    openLastOpenedProject();

    fileViewModel.monitorMessages(
        getViewLifecycleOwner(),
        observer -> {
          if (observer != null) {
            logger.e(LOG_TAG, observer.second);
          }
        });

    fileViewModel.observePickedFiles(
        getViewLifecycleOwner(),
        file -> {
          if (file != null && file.getPath() != null) {
            if (Wizard.getMimeType(requireContext(), file).equals(ZIP.toString())
                || file.getName().endsWith(".zip")) {
              mMainViewModel.setZipFile(file);
            } else {
              openFileInPane(file);
            }
          }
        });

    fileViewModel.observePickedFolders(
        getViewLifecycleOwner(),
        file -> {
          if (file != null && file.getPath() != null) {
            mMainViewModel.setTreeViewFragmentTreeDir(file);
          }
        });
  }

  @Override
  public void onSaveInstanceState(@NonNull Bundle outState) {
    if (rootView instanceof AllowChildInterceptDrawerLayout) {
      outState.putBoolean(
          "start_drawer_state",
          ((AllowChildInterceptDrawerLayout) rootView).isDrawerOpen(GravityCompat.START));
    }
    super.onSaveInstanceState(outState);
  }

  private void restoreViewState(@NonNull Bundle state) {
    if (rootView instanceof AllowChildInterceptDrawerLayout) {
      boolean drawerState = state.getBoolean("start_drawer_state", false);
      mMainViewModel.setDrawerState(drawerState);
    }
  }

  @Override
  public void onPrepareMenu(@NonNull Menu menu) {
    onPrepareToolbarOptionsMenus(menu);
  }

  @Override
  public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
    menuInflater.inflate(R.menu.main_menu, menu);
    if (menu instanceof MenuBuilder) {
      var menuBuilder = (MenuBuilder) menu;
      menuBuilder.setOptionalIconsVisible(true);

      for (MenuItem item : menuBuilder.getVisibleItems()) {
        int iconMarginPx = BaseUtil.dp(MENU_ICON_MARGIN);

        if (item.getIcon() != null) {
          if (SDKUtil.isGreaterThan(API.ANDROID_5)) {
            item.setIcon(new InsetDrawable(item.getIcon(), iconMarginPx, 0, iconMarginPx, 0));
          }
        }
      }
    }
  }

  @Override
  public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
    return onToolbarOptionsMenuItemSelected(menuItem);
  }

  /**
   * Invalidates the {@link android.view.Menu} to ensure that what is displayed matches the current
   * internal state of the menu.
   *
   * <p>This should be called whenever the state of the menu is changed, such as items being removed
   * or disabled based on some user event.
   *
   * @see {@link MenuHost}
   */
  public void invalidateMenu() {
    requireActivity().invalidateMenu();
  }

  @Override
  public void onDestroyView() {
    super.onDestroyView();
    binding = null;
    // mMainViewModel.getDrawerState().removeObservers(getViewLifecycleOwner());
    mMainViewModel.getToolbarTitle().removeObservers(getViewLifecycleOwner());
    mMainViewModel.getToolbarSubTitle().removeObservers(getViewLifecycleOwner());
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    onBackPressedCallback.setEnabled(false);
  }

  @Override
  public void onStart() {
    super.onStart();
    if (!EventBus.getDefault().isRegistered(this)) {
      EventBus.getDefault().register(this);
    }
  }

  @Override
  public void onStop() {
    super.onStop();
    if (EventBus.getDefault().isRegistered(this)) {
      EventBus.getDefault().unregister(this);
    }
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void onEditorModificationEvent(EditorModificationEvent event) {
    invalidateMenu();
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void onCurrentPaneChangeEvent(@NonNull CurrentPaneEvent event) {
    currentPanePair = Pair.create(event.index, event.pane);
  }

  @Override
  public void onSharedPreferenceChanged(SharedPreferences pref, String key) {
    switch (key) {
      case SharedPreferenceKeys.KEY_SHARE_STATISTICS:
        if (PreferencesUtils.canShareAnynomousStatistics()) User.registerSession();
        break;
    }
  }

  public void closeApp() {
    onBackPressedCallback.setEnabled(true);
  }

  private void onPrepareToolbarOptionsMenus(Menu menu) {
    CodeEditorPane editorPane = getSelectedCodeEditorPane();
    WebViewPane webViewPane = getSelectedWebViewPane();

    if (editorPane != null) {
      // code editor search panel
      menu.setGroupVisible(R.id.group_editor_actions, true);
      menu.setGroupVisible(R.id.group_unredo, true);

      if (editorPane.isReadOnlyMode()) {
        menu.setGroupEnabled(R.id.group_unredo, false);
        menu.setGroupEnabled(R.id.group_content_edit, false);
      } else {
        menu.setGroupEnabled(R.id.group_unredo, true);
        menu.setGroupVisible(R.id.group_content_edit, true);
        menu.findItem(R.id.menu_undo).setEnabled(editorPane.canUndo());
        menu.findItem(R.id.menu_redo).setEnabled(editorPane.canRedo());
      }
      menu.findItem(R.id.menu_run).setVisible(Constants.isMarkUp(editorPane.getFile()));
      menu.findItem(R.id.menu_save_file).setEnabled(editorPane.isModified());
      menu.findItem(R.id.menu_read_only_mode).setChecked(editorPane.isReadOnlyMode());
      // menu.findItem(R.id.?).setEnabled(!BaseUtil.isSoftInputVisible(this));
    } else if (webViewPane != null) {
      menu.setGroupVisible(R.id.group_content_edit, false);
      // code editor search panel
      menu.setGroupVisible(R.id.group_editor_actions, false);
      menu.setGroupVisible(R.id.group_unredo, true);

      menu.findItem(R.id.menu_liveserver).setVisible(true);
      menu.findItem(R.id.menu_zoom).setChecked(webViewPane.isZoomable());
      menu.findItem(R.id.menu_desktop_mode).setChecked(webViewPane.isDeskTopMode());
      menu.findItem(R.id.menu_redo).setEnabled(webViewPane.canRedo());
      menu.findItem(R.id.menu_undo).setEnabled(webViewPane.canUndo());
    }
  }

  private boolean onToolbarOptionsMenuItemSelected(MenuItem item) {
    var id = item.getItemId();
    CodeEditorPane editorPane = getSelectedCodeEditorPane();
    WebViewPane webViewPane = getSelectedWebViewPane();

    if (editorPane != null && editorPane.getEditor() != null) {
      if (id == R.id.menu_run) {
        // save editor content ahead of preview
        editorPane.saveEditor();
        mMainViewModel.setWebViewPaneFile(editorPane.getFile());
      } else if (id == R.id.menu_undo) editorPane.undo();
      else if (id == R.id.menu_redo) editorPane.redo();
      else if (id == R.id.menu_save_file) editorPane.saveEditor();
      else if (id == R.id.menu_findFile) editorPane.openSearchPanel(true);
      else if (id == R.id.menu_jump_to_line) editorPane.doJumpToLine();
      else if (id == R.id.menu_read_only_mode) {
        editorPane.makeReadOnly(!item.isChecked());
        item.setChecked(!item.isChecked());
      } else if (id == R.id.menu_copy_line) {
        editorPane.getEditor().copyText();
      } else if (id == R.id.menu_cut_line) {
        editorPane.getEditor().cutLine();
      } else if (id == R.id.menu_delete_line) {
        editorPane.getEditor().deleteLine();
      } else if (id == R.id.menu_replace_line) {
        editorPane.getEditor().replaceCurrLine();
      } else if (id == R.id.menu_duplicate_line) {
        editorPane.getEditor().duplicateLine();
      } else if (id == R.id.menu_convert_to_lowercase) {
        editorPane.getEditor().convertSelectionToLowerCase();
      } else if (id == R.id.menu_convert_to_uppercase) {
        editorPane.getEditor().convertSelectionToUpperCase();
      } else if (id == R.id.menu_reset_color_schemes) {
        editorPane.refreshEditorLanguageSyntax();
      }
    } else if (webViewPane != null) {
      WebView webView = webViewPane.getWebView();
      if (id == R.id.menu_undo) {
        if (webView.canGoBack()) webView.goBack();
        else IdeApplication.toastShort(R.string.alrt_cannot_go_back);
      } else if (id == R.id.menu_redo) {
        if (webView.canGoForward()) webView.goForward();
        else IdeApplication.toastShort(R.string.alrt_cannot_go_forward);
      } else if (id == R.id.menu_zoom) {
        webViewPane.setZoomable(!item.isChecked());
        item.setChecked(!item.isChecked());
      } else if (id == R.id.menu_desktop_mode) {
        webViewPane.enableDeskTopMode(!item.isChecked());
        item.setChecked(!item.isChecked());
      } else if (id == R.id.menu_refresh) webViewPane.refresh();
      else if (id == R.id.menu_open_in_browser) webViewPane.openInDeviceBrowser();
      else if (id == R.id.menu_copy_url) {
        var url = webViewPane.getWebView().getOriginalUrl();
        if (!Wizard.isEmpty(url)) BaseUtil.copyToClipBoard(url, true);
      }
    }
    invalidateMenu();
    return true;
  }

  /**
   * Get the selected code editor pane from the {@code MainViewModel}
   *
   * @return The selected code editor pane
   */
  private CodeEditorPane getSelectedCodeEditorPane() {
    var pair = currentPanePair;
    if (pair != null) {
      Pane current = pair.second;
      if (current != null && current instanceof CodeEditorPane) {
        return (CodeEditorPane) current;
      }
    }
    return null;
  }

  /**
   * Get the selected web view pane from the {@code MainViewModel}
   *
   * @return The selected web view pane
   */
  private WebViewPane getSelectedWebViewPane() {
    var pair = currentPanePair;
    if (pair != null) {
      Pane current = pair.second;
      if (current != null && current instanceof WebViewPane) {
        return (WebViewPane) current;
      }
    }
    return null;
  }

  /**
   * Open a file in base fragment which is added to the pane system
   *
   * @param file the file to be opened
   */
  public void openFileInPane(File file) {
    // BaseFragment performs sanity check for invalid files
    mMainViewModel.openEditorFile(file);
    invalidateMenu();
  }

  public void openFolderInTreeViewFragment(File dir) {
    // BaseFragment performs sanity check for invalid files
    mMainViewModel.setTreeViewFragmentTreeDir(dir);
    invalidateMenu();
  }

  public void openFolderFromManager() {
    if (lifeCycleObserver != null) lifeCycleObserver.pickFolder();
  }

  public void openFileFromManager() {
    if (lifeCycleObserver != null) lifeCycleObserver.pickFile();
  }

  public void openZipFileFromManager() {
    if (lifeCycleObserver != null) lifeCycleObserver.pickZipFile();
  }

  public void createFileFromManager() {
    var dialogBinding = LayoutDialogTextInputBinding.inflate(LayoutInflater.from(requireContext()));
    var builder = new MaterialAlertDialogBuilder(requireContext());

    builder.setTitle(R.string.new_file);
    builder.setView(dialogBinding.getRoot());
    dialogBinding.tilName.setHint(getString(R.string.prompt_file_name));

    builder.setPositiveButton(
        getString(R.string.next),
        (dialog, which) -> {
          var prepName = dialogBinding.tilName.getEditText().getText().toString();
          if (prepName == null || prepName.isEmpty()) {
            if (lifeCycleObserver != null)
              lifeCycleObserver.createFile(getString(R.string.untitled));
          } else {
            if (lifeCycleObserver != null) lifeCycleObserver.createFile(prepName);
          }
        });

    builder.setNegativeButton(getString(R.string.cancel), null);
    builder.show();
  }

  private void checkPlugins() {
    logger.d(LOG_TAG, getString(R.string.msg_checking_plugins));
    if (!FileUtil.Path.ERUDA_CONSOLE.exists()) {
      logger.w(LOG_TAG, getString(R.string.msg_js_plugin_absent));
      try {
        logger.i(LOG_TAG, getString(R.string.msg_installing_js_console_plugins));
        Archive.unzipFromAssets(
            requireContext(),
            "plugins/eruda.min.zip",
            FileUtil.Path.PLUGINS_FOLDER.getAbsolutePath());
      } catch (IOException e) {
        logger.e(LOG_TAG, e.getMessage());
      }
    }
  }

  public FragmentMainBinding getBinding() {
    return this.binding;
  }

  private void openLastOpenedProject() {

    if (PreferencesUtils.openLastOpenedProject()) {
      try {
        var filePath =
            PreferencesUtils.getLastOpenedProjectPreferences()
                .getString(SharedPreferenceKeys.KEY_LAST_OPENED_PROJECT, "");
        if (!Wizard.isEmpty(filePath)) {

          var projectFile = new File(filePath);
          if (projectFile.exists() && projectFile.isDirectory()) {
            mMainViewModel.setTreeViewFragmentTreeDir(projectFile);
          }
        }
      } catch (Throwable e) {
        // corrupted thus clear
        PreferencesUtils.clearPerference(
            PreferencesUtils.getLastOpenedProjectPreferences(),
            SharedPreferenceKeys.KEY_LAST_OPENED_PROJECT);
        logger.e(LOG_TAG, "Failed to reopen last opened project" + "\n\n" + e.toString());
      }
    }
  }
}
