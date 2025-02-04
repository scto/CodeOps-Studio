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
 
package com.eup.codeopsstudio.domain;

import com.eup.codeopsstudio.models.user.User;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Domain for formatting date
 *
 * <p>As recommended by the article<a href="https://developer.android.com/topic/architecture>Guide
 * to app architecture</a>.
 *
 * @author EUP
 */
public class FormatDateUseCase {

  private SimpleDateFormat formatter;

  public FormatDateUseCase(User user) {
    formatter = new SimpleDateFormat(user.getPreferredDateFormat(), user.getPreferredLocale());
    // Who hates UTC?
    formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
  }

  public String format(long timestamp) {
    return format(new Date(timestamp));
  }

  public String format(Date date) {
    return formatter.format(date);
  }
}
