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
package com.helger.phlox.pdf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.Test;

/**
 * Test class for class {@link EFacturXAttachmentFormat}.
 *
 * @author Philip Helger
 */
public final class EFacturXAttachmentFormatTest
{
  private static byte [] _bytes (final String sText)
  {
    return sText.getBytes (StandardCharsets.ISO_8859_1);
  }

  @Test
  public void testGetFromMimeType ()
  {
    assertEquals (EFacturXAttachmentFormat.PDF, EFacturXAttachmentFormat.getFromMimeTypeOrNull ("application/pdf"));
    assertEquals (EFacturXAttachmentFormat.XML, EFacturXAttachmentFormat.getFromMimeTypeOrNull ("text/xml"));
    assertEquals (EFacturXAttachmentFormat.XML, EFacturXAttachmentFormat.getFromMimeTypeOrNull ("application/xml"));
    assertEquals (EFacturXAttachmentFormat.CSV,
                  EFacturXAttachmentFormat.getFromMimeTypeOrNull (" Text/CSV; charset=UTF-8 "));
    // EN 16931 permits PNG, Factur-X does not
    assertNull (EFacturXAttachmentFormat.getFromMimeTypeOrNull ("image/png"));
    assertNull (EFacturXAttachmentFormat.getFromMimeTypeOrNull ("application/octet-stream"));
    assertNull (EFacturXAttachmentFormat.getFromMimeTypeOrNull (null));
  }

  @Test
  public void testDetect ()
  {
    assertEquals (EFacturXAttachmentFormat.PDF, EFacturXAttachmentFormat.detectOrNull (_bytes ("%PDF-1.7\n")));
    assertEquals (EFacturXAttachmentFormat.GIF, EFacturXAttachmentFormat.detectOrNull (_bytes ("GIF89a\u0000\u0001")));
    assertEquals (EFacturXAttachmentFormat.JPG,
                  EFacturXAttachmentFormat.detectOrNull (new byte [] { (byte) 0xff, (byte) 0xd8, (byte) 0xff, 0 }));
    assertEquals (EFacturXAttachmentFormat.TIFF,
                  EFacturXAttachmentFormat.detectOrNull (new byte [] { 'I', 'I', 0x2a, 0x00, 0 }));
    assertEquals (EFacturXAttachmentFormat.XML, EFacturXAttachmentFormat.detectOrNull (_bytes ("  <?xml version=\"1.0\"?><a/>")));
    assertEquals (EFacturXAttachmentFormat.JSON, EFacturXAttachmentFormat.detectOrNull (_bytes ("{\"a\":1}")));
    assertEquals (EFacturXAttachmentFormat.TXT, EFacturXAttachmentFormat.detectOrNull (_bytes ("a;b;c\n1;2;3\n")));
    assertEquals (EFacturXAttachmentFormat.TXT, EFacturXAttachmentFormat.detectOrNull (new byte [0]));
    // PNG is binary and not permitted
    assertNull (EFacturXAttachmentFormat.detectOrNull (new byte [] { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 0 }));
    // A zip that is neither XLSX nor ODS
    assertNull (EFacturXAttachmentFormat.detectOrNull (new byte [] { 'P', 'K', 0x03, 0x04, 0, 0 }));
  }

  @Test
  public void testIsMatchingContent ()
  {
    assertTrue (EFacturXAttachmentFormat.PDF.isMatchingContent (EFacturXAttachmentFormat.PDF));
    assertFalse (EFacturXAttachmentFormat.PDF.isMatchingContent (EFacturXAttachmentFormat.TXT));
    // Plain text accepts any text
    assertTrue (EFacturXAttachmentFormat.CSV.isMatchingContent (EFacturXAttachmentFormat.TXT));
    assertTrue (EFacturXAttachmentFormat.TXT.isMatchingContent (EFacturXAttachmentFormat.XML));
    assertTrue (EFacturXAttachmentFormat.TXT.isMatchingContent (EFacturXAttachmentFormat.JSON));
    assertFalse (EFacturXAttachmentFormat.XML.isMatchingContent (EFacturXAttachmentFormat.TXT));
  }
}
