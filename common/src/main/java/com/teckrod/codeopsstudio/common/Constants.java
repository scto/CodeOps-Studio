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
 
package com.eup.codeopsstudio.common;

import com.eup.codeopsstudio.common.util.FileUtil;
import java.io.File;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Set;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * A class containing common constants used by CodeOps Studio.
 *
 * @author EUP
 */
public final class Constants {

  public static final GregorianCalendar EXPIRATION_SEASON =
      new GregorianCalendar(2026, Calendar.MARCH, 4);

  public static final Set<String> WEB_MARKUP_LANGUAGE =
      Collections.unmodifiableSet(new HashSet<>(Arrays.asList("html", "htm")));
  public static final Set<String> MODIFYABLE_EXTERNAL_STORAGE_IDS =
      Collections.unmodifiableSet(new HashSet<>(Arrays.asList("primary", "home")));
  public static final Charset DEFAULT_CHAR_SET = StandardCharsets.UTF_8;
  public static final Set<String> PREVIEWABLE_EXTENSIONS =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  "jpg", "jpeg", "png", "bmp", "gif", "webp", "tiff", "ico", "psd", "raw", "svg",
                  "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "rtf",
                  "zip", "rar", "tar", "gz", "7z", "bz2", "xz", "pdf", "doc", "docx", "xls", "xlsx",
                  "ppt", "pptx", "odt", "ods", "odp", "rtf", "mp3", "wav", "ogg", "flac", "aac",
                  "wma", "m4a", "ac3", "avi", "mp4", "mov", "mkv", "wmv", "flv", "webm", "3gp",
                  "rmvb", "m4v")));

  public static final long AVG_WAIT_MILLS = 250; // MillSeconds
  public static final long TOGGLE_TREENODE_ANIM_TIME = 500; // MillSeconds

  public static boolean isMarkUp(final File file) {
    if (file == null) return false;
    final var ext = FileUtil.getFileExtension(file);
    if (ext != null & WEB_MARKUP_LANGUAGE.contains(ext)) {
      return true;
    }
    return false;
  }

  /**
   * Checks if a file is preview able
   *
   * @param file The file to check if it could be opened in the webview
   * @return True if @param file is preview able and false if it's not
   */
  public static boolean isPreviewAble(File file) {
    if (file == null) return false;
    final var ext = FileUtil.getFileExtension(file);
    if (ext != null & PREVIEWABLE_EXTENSIONS.contains(ext)) {
      return true;
    }
    return false;
  }

  /**
   * @see DefaultFileEncodingDialogPreference#resetEncoding()
   */
  public static final String FALLBACK_FILE_ENCODING = "UTF-8";

  public static final String APP_PACKAGE_NAME = ContextManager.getPackageName();
  public static final String EDITOR_TYPE_CODE = "CODE_EDITOR";
  public static final String EDITOR_TYPE_PAGE = "PAGE_EDITOR";
  public static final String EDITOR_FILE_PATH_KEY = "editor_file_path";
  // Textual constants
  public static final String BACK_SPACE = "\b";
  public static final String NEXT_LINE = "\n";
  public static final String SPACE = " ";
  public static final String TAB = "\t";
  // Shared preferences keys
  public static final String CHANGE_LOG_SHARED_PREF_KEY = "changelog_data";
  public static final String RECENT_PROJECTS_KEY = "recent_projects_key";
  // URLS
  public static final String Telegram = "https://t.me/codeopsstudio";
  public static final String X = "https://x.com/codeopsstudio";
  public static final String DEFAULT_CHANGE_LOG_URL =
      "https://raw.githubusercontent.com/euptron/CodeOps-Studio/main/release-notes.json";
  public static final String WEBSITE_URL = "https://codeopsstudio.blogspot.com";
  public static final String DOCUMENTATION_URL =
      "https://codeopsstudio.blogspot.com/p/documentation.html";
  public static final String GOOGLE_PLAY_APP_URL =
      "https://play.google.com/store/apps/details?id=" + ContextManager.getPackageName();
  public static final String GITHUB_URL = "https://github.com/euptron/CodeOps-Studio";
  public static final String CHECK_UPDATE_URL = GITHUB_URL;
  public static final String CHECK_UPDATE_GITHUB_URL =
      "https://github.com/euptron/CodeOps-Studio/releases";
  public static final String PRIVACY_POLICY_URL =
      "https://codeopsstudio.blogspot.com/p/privacy-policy.html";
  public static final String TERMS_OF_SERVICE_URL =
      "https://codeopsstudio.blogspot.com/p/terms-of-service.html";

  // Inner class for shared preference keys
  public static class SharedPreferenceKeys {
    public static final String KEY_RECENT_PROJECTS = "recent_projects";
    public static final String KEY_LAST_OPENED_PROJECT = "last_opened_project";
    public static final String KEY_PERSISTED_PANES = "persisted_cues";
    /*
     * Editor Preferences
     * <p> Aliases
     * NAV = navigation
     * SI = symbol input
     * FUN = function
     * NUM = number
     * NP = non printable
     */
    public static final String KEY_CODE_EDITOR_FONT_SIZE = "pref_code_editor_font_size";
    public static final String KEY_CODE_EDITOR_FONT = "pref_code_editor_font";
    public static final String KEY_SHOW_WELCOME_PANE = "pref_show_welcome_pane";
    public static final String KEY_CODE_EDITOR_NP_PAINT_FLAGS = "pref_code_editor_npc";
    public static final String KEY_CODE_EDITOR_LINE_HEIGHT = "pref_code_editor_line_height";
    public static final String KEY_CODE_EDITOR_TAB_SIZE = "pref_code_editor_tab_size";
    public static final String KEY_CODE_EDITOR_FONT_LIAGTURES = "pref_code_editor_font_liagtures";
    public static final String KEY_CODE_EDITOR_WORD_WRAP = "pref_code_editor_word_wrap";
    public static final String KEY_CODE_EDITOR_TAB_INDENT = "pref_code_editor_tab_indent";
    public static final String KEY_CODE_EDITOR_ICU = "pref_code_editor_icu";
    public static final String KEY_CODE_EDITOR_AUTO_SAVE = "pref_code_editor_auto_save";
    public static final String KEY_CODE_EDITOR_RELATIVE_CLOSE_DEPTH =
        "pref_code_editor_relative_close_depth";
    public static final String KEY_CODE_EDITOR_PIN_LINE_NUM = "pref_code_editor_pin_line_numbers";
    public static final String KEY_CODE_EDITOR_SI_PANEL = "pref_code_editor_symbol_panel";
    public static final String KEY_CODE_EDITOR_FUN_PANEL = "pref_code_editor_fun_panel";
    public static final String KEY_CODE_EDITOR_NAV_PANEL = "pref_code_editor_nav_panel";
    public static final String KEY_CODE_EDITOR_MAGNIFIER = "pref_code_editor_use_magnifier";
    public static final String KEY_CODE_EDITOR_STICKY_SCROLL = "pref_code_editor_sticky_scroll";
    public static final String KEY_CODE_EDITOR_AUTO_CLOSE_BRACKET =
        "pref_code_editor_auto_close_bracket";
    public static final String KEY_CODE_EDITOR_SCROLL_BAR = "pref_code_editor_scroll_bar";
    public static final String KEY_CODE_EDITOR_HARDWARE_ACCLERATION =
        "pref_code_editor_hardware_accleration";
    public static final String KEY_CODE_EDITOR_LINE_NUMBERS = "pref_code_editor_line_numbers";
    public static final String KEY_CODE_EDITOR_DELETE_EMPTY_LINE =
        "pref_code_editor_delete_empty_line_bck_key_event";
    public static final String KEY_CODE_EDITOR_DELETE_TAB =
        "pref_code_editor_delete_tab_bck_key_event";
    public static final String KEY_CODE_EDITOR_ANIMATE_AUTO_COMP_WINDOW =
        "pref_code_editor_animate_auto_complt_window";
    public static final String KEY_CODE_EDITOR_HIGHLIGHT_BRACKET =
        "pref_code_editor_highlight_brckt";
    public static final String KEY_CODE_EDITOR_AUTO_COMPLETE = "pref_code_editor_auto_complete";
    public static final String KEY_CODE_EDITOR_CURSOR_BLINK_PERIOD =
        "pref_code_editor_cursor_blnk_period";
    public static final String KEY_OPEN_LAST_OPENED_PROJECT = "pref_open_last_project";
    public static final String KEY_CODE_EDITOR_CLOSE_UNPINNED_PROJECT_PANES =
        "pref_code_editor_close_unpinned_project_panes";

    /**
     * The SharedPreference associate for the default file encoding.
     *
     * <p>In CodeOps Studio a file is opened using it's own encoding as detected by the {@link
     * EncodingDetector} if the detector fails it default to UTF-8. Making this useful for editing
     * files as it is and saving files universally using a single charset.
     */
    public static final String KEY_CODE_EDITOR_DEFAULT_FILE_ENCODING =
        "pref_editor_default_file_encoding";

    // General Configuration Preferences
    public static final String KEY_APP_THEME = "pref_app_theme";
    public static final String KEY_DYNAMIC_COLOURS = "pref_dynamic_colours";
    // Privacy Preferences
    public static final String KEY_SHARE_STATISTICS = "pref_share_stats";
    public static final String KEY_PACKAGE_NAME = "pref_pkg_name";
    public static final String KEY_VERSION_CODE = "pref_app_version_code";
    public static final String KEY_VERSION_NAME = "pref_app_version_name";
    public static final String KEY_DEVICE_MODEL = "pref_device_model";
    public static final String KEY_SDK_VERSION = "pref_sdk_version";
    public static final String KEY_BUILD_ID = "pref_build_id";
    public static final String KEY_RELEASE = "pref_release";
    public static final String KEY_DEVICE_BOARD = "pref_board";
    public static final String KEY_DEVICE_BRAND = "pref_brand";
    public static final String KEY_CPU_ARCH = "pref_cpu_arch";
    public static final String KEY_DEVICE_COUNTRY = "pref_country";
    public static final String KEY_LOCALE = "pref_locale";
    // Other Preferences
    public static final String KEY_OUTLINE_ICONS = "pref_useoutlined_icons";
    public static final String KEY_GOOGLE_JSON_FORMATTER = "pref_google_jsonformatter";
    public static final String KEY_RECENT_FOLDER = "recent_folder_path";

    /** Key for storing the project save path in SharedPreferences. */
    public static final String KEY_PROJECT_SAVE_PATH = "projects_save_path";
  }
}
