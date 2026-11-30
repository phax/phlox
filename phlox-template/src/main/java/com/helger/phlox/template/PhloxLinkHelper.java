/*
 * Copyright (C) 2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.phlox.template;

import org.jspecify.annotations.Nullable;

/**
 * Decides which link targets of a template reach the output, because a target can contain values of
 * the invoice. The HTML and the PDF writer share this check, so a target is a link in both formats
 * or in none. It does not depend on any global setting.
 *
 * @author Philip Helger
 */
public final class PhloxLinkHelper
{
  private static final String [] SAFE_PREFIXES = { "http://", "https://", "mailto:" };

  private PhloxLinkHelper ()
  {}

  /**
   * Check if a link target is safe to be followed by the reader of the output. Only absolute targets
   * with a known harmless scheme qualify. A relative target is no link either, because it could
   * point to another host (<code>//host</code>) or to a resource next to the output.
   *
   * @param sDestination
   *        The link target. May be {@code null}.
   * @return {@code true} only for a target that starts with <code>http://</code>,
   *         <code>https://</code> or <code>mailto:</code> (case insensitive) and has more after
   *         it.
   */
  public static boolean isSafeLink (@Nullable final String sDestination)
  {
    if (sDestination == null)
      return false;
    for (final String sPrefix : SAFE_PREFIXES)
      if (sDestination.length () > sPrefix.length () &&
          sDestination.regionMatches (true, 0, sPrefix, 0, sPrefix.length ()))
        return true;
    return false;
  }
}
