/* **************************************************************************************
 * Copyright (c) 2026 Calypso Networks Association https://calypsonet.org/
 *
 * See the NOTICE file(s) distributed with this work for additional information
 * regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the terms of the
 * Eclipse Public License 2.0 which is available at http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 ************************************************************************************** */
package org.eclipse.keyple.logging.android.timber.internal

import org.eclipse.keyple.core.util.logging.Logger
import timber.log.Timber

/**
 * An implementation of the Keyple's [Logger] interface that delegates all logging operations to
 * Android Timber.
 *
 * **Note:** `isXxxEnabled()` methods return true if a least one Timber tree is planted, because
 * Timber does not expose runtime log level state. Filtering is delegated to Timber Trees.
 *
 * @since 1.0.0
 */
internal class TimberLogger(className: String) : Logger {

  private val safeTag = generateTag(className)

  private companion object {

    private const val MAX_TAG_LENGTH = 23

    /**
     * Generates a tag for logging that complies with Android's maximum length constraint.
     *
     * <p>Android log tags have a maximum length of 23 characters. This function shortens the
     * provided `fullClassName` if it exceeds this limit.
     *
     * <p>The shortening strategy is as follows:
     * <ul>
     * <li>If the class name is already short enough, it is returned as is.
     * <li>If it's too long and contains a package name, the package name is compressed by taking
     *   only the first letter of each part (e.g., `org.eclipse.keyple` becomes `oek`).
     * <li>The final tag is formed by concatenating the compressed package and the simple class
     *   name, then truncating it to the maximum allowed length if necessary.
     * <li>If there's no package name, the `fullClassName` is simply truncated to the maximum
     *   length.
     * </ul>
     *
     * @param fullClassName The fully qualified class name to be used as a base for the tag.
     * @return A string suitable for use as an Android log tag, no longer than 23 characters.
     */
    private fun generateTag(fullClassName: String): String {
      if (fullClassName.length <= MAX_TAG_LENGTH) {
        return fullClassName
      }
      val lastDotIndex = fullClassName.lastIndexOf('.')
      if (lastDotIndex == -1) {
        return fullClassName.take(MAX_TAG_LENGTH)
      }
      val className = fullClassName.substring(lastDotIndex + 1)
      val packageName = fullClassName.take(lastDotIndex)
      val compressedPackage = packageName.split(".").joinToString("") { it.first().toString() }
      return "$compressedPackage.$className".take(MAX_TAG_LENGTH)
    }

    /**
     * Maps an SLF4J-style message template to a Timber-compatible format.
     *
     * This function converts the SLF4J placeholder `{}` to the format specifier `%s` used by Timber
     * and Android's `String.format`. This allows SLF4J-style log messages with deferred argument
     * formatting to be correctly processed by Timber.
     *
     * For example, the template "User {} logged in from {}" becomes "User %s logged in from %s".
     *
     * @return A new string with placeholders converted for Timber.
     */
    private fun mapSlf4jToTimberTemplate(template: String) = template.replace("{}", "%s")
  }

  override fun isTraceEnabled() = Timber.treeCount > 0

  override fun isDebugEnabled() = Timber.treeCount > 0

  override fun isInfoEnabled() = Timber.treeCount > 0

  override fun isWarnEnabled() = Timber.treeCount > 0

  override fun isErrorEnabled() = Timber.treeCount > 0

  override fun trace(message: String, vararg args: Any?) {
    if (isTraceEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).v(message)
      } else {
        Timber.tag(safeTag).v(mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun debug(message: String, vararg args: Any?) {
    if (isDebugEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).d(message)
      } else {
        Timber.tag(safeTag).d(mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun info(message: String, vararg args: Any?) {
    if (isInfoEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).i(message)
      } else {
        Timber.tag(safeTag).i(mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun warn(message: String, vararg args: Any?) {
    if (isWarnEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).w(message)
      } else {
        Timber.tag(safeTag).w(mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun error(message: String, vararg args: Any?) {
    if (isErrorEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).e(message)
      } else {
        Timber.tag(safeTag).e(mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun warn(message: String, throwable: Throwable?, vararg args: Any?) {
    if (isWarnEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).w(throwable, message)
      } else {
        Timber.tag(safeTag).w(throwable, mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }

  override fun error(message: String, throwable: Throwable?, vararg args: Any?) {
    if (isErrorEnabled()) {
      if (args.isEmpty()) {
        Timber.tag(safeTag).e(throwable, message)
      } else {
        Timber.tag(safeTag).e(throwable, mapSlf4jToTimberTemplate(message), *args)
      }
    }
  }
}
