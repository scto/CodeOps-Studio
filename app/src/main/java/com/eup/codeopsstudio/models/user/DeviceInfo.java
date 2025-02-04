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
 
package com.eup.codeopsstudio.models.user;

import android.content.Context;
import com.eup.codeopsstudio.util.Wizard;
import java.util.Locale;

/**
 * Model representing the device info required for analytical purposes
 *
 * @author EUP
 */
public class DeviceInfo {

  private final String appVersionName;
  private final String appPackageName;
  private final String appVersionCode;
  private final int appVersionCodeInt;
  private final String model;
  private final String sdkVersion;
  private final String buildID;
  private final String release;
  private final String board;
  private final String brand;
  private final String cpuArchitecture;
  private final String country;
  private final String localeLanguage;
  private final String localeCountry;

  /** This locale is diff from User#preferredLocale */
  private final Locale locale;

  public DeviceInfo(Context context) {
    this.appPackageName = Wizard.getAppVersionName(context);
    this.appVersionCode = Wizard.getAppVersionCode(context);
    this.appVersionCodeInt = Wizard.getAppVersionCodeInteger(context);
    this.appVersionName = Wizard.getAppVersionName(context);
    this.model = Wizard.getDeviceBuildModel();
    this.sdkVersion = Wizard.getDeviceSDKVersion();
    this.buildID = Wizard.getDeviceBuildID();
    this.release = Wizard.getDeviceReleaseVersion();
    this.board = Wizard.getDeviceBoard();
    this.brand = Wizard.getDeviceManuFacturer();
    this.cpuArchitecture = Wizard.getDeviceArchitecture();
    this.country = Wizard.getDeviceCountry(context);
    this.localeLanguage = Wizard.getDeviceLocaleLanguage();
    this.localeCountry = Wizard.getLocaleCountry(context);
    this.locale = new Locale(localeLanguage);
  }

  public String getAppVersionName() {
    return this.appVersionName;
  }

  public String getAppPackageName() {
    return this.appPackageName;
  }

  public String getAppVersionCode() {
    return this.appVersionCode;
  }
  
  public int getAppVersionCodeInt() {
    return this.appVersionCodeInt;
  }

  public String getModel() {
    return this.model;
  }

  public String getSdkVersion() {
    return this.sdkVersion;
  }

  public String getBuildID() {
    return this.buildID;
  }

  public String getRelease() {
    return this.release;
  }

  public String getBoard() {
    return this.board;
  }

  public String getBrand() {
    return this.brand;
  }

  public String getCpuArchitecture() {
    return this.cpuArchitecture;
  }

  public String getCountry() {
    return this.country;
  }

  public Locale getLocale() {
    return this.locale;
  }

  public String getLocaleLanguage() {
    return this.localeLanguage;
  }

  public String getLocaleCountry() {
    return this.localeCountry;
  }
}
