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
 
package com.eup.codeopsstudio.git;

import org.eclipse.jgit.lib.BatchingProgressMonitor;

public class BatchProgressMonitor extends BatchingProgressMonitor {

  private String url;
  private CloneListener listener;

  public BatchProgressMonitor(CloneListener listener, String url) {
    this.url = url;
    this.listener = listener;
  }

  @Override
  protected void onUpdate(String taskName, int workCurr) {
    String msg = String.format("[%s] %s %d", url, taskName, workCurr);
    listener.onUpdateMessage(msg);
  }

  @Override
  protected void onEndTask(String taskName, int workCurr) {
    String msg = String.format("[%s] %s %d", url, taskName, workCurr);
    listener.onUpdateMessage(msg);
  }

  @Override
  protected void onUpdate(String taskName, int workCurr, int workTotal, int percentDone) {
    String msg =
        String.format("[%s] %s (%d/%d) %d", url, taskName, workCurr, workTotal, percentDone);
    listener.onUpdateMessage(msg);
    listener.onProgress(percentDone);
  }

  @Override
  protected void onEndTask(String taskName, int workCurr, int workTotal, int percentDone) {
    String msg =
        String.format("[%s] %s (%d/%d) %d", url, taskName, workCurr, workTotal, percentDone);
    listener.onUpdateMessage(msg);
  }
}
