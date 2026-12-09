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

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * The formats of additional attachments that §6.4 of Factur-X 1.10 / ZUGFeRD 2.6 permits, with their
 * MIME types and a detection of the format from the content (BR-HYBRID-19). The same logic as in
 * kaltblut, which checks the output in the tests.
 *
 * @author Philip Helger
 */
enum EFacturXAttachmentFormat
{
  PDF ("PDF", "application/pdf"),
  TXT ("TXT", "text/plain"),
  GIF ("GIF", "image/gif"),
  TIFF ("TIFF", "image/tiff"),
  JPG ("JPG", "image/jpeg"),
  CSV ("CSV", "text/csv"),
  XML ("XML", "text/xml", "application/xml"),
  JSON ("JSON", "application/json"),
  XLS ("XLS", "application/vnd.ms-excel"),
  XLSX ("XLSX", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
  ODS ("ODS", "application/vnd.oasis.opendocument.spreadsheet");

  /** The number of leading bytes that decide whether the content is text */
  private static final int TEXT_SNIFF_BYTES = 8192;

  private static final byte [] MAGIC_PDF = "%PDF-".getBytes (StandardCharsets.US_ASCII);
  private static final byte [] MAGIC_GIF87 = "GIF87a".getBytes (StandardCharsets.US_ASCII);
  private static final byte [] MAGIC_GIF89 = "GIF89a".getBytes (StandardCharsets.US_ASCII);
  private static final byte [] MAGIC_TIFF_LE = { 'I', 'I', 0x2a, 0x00 };
  private static final byte [] MAGIC_TIFF_BE = { 'M', 'M', 0x00, 0x2a };
  private static final byte [] MAGIC_JPG = { (byte) 0xff, (byte) 0xd8, (byte) 0xff };
  private static final byte [] MAGIC_OLE2 = { (byte) 0xd0,
                                              (byte) 0xcf,
                                              0x11,
                                              (byte) 0xe0,
                                              (byte) 0xa1,
                                              (byte) 0xb1,
                                              0x1a,
                                              (byte) 0xe1 };
  private static final byte [] MAGIC_ZIP = { 'P', 'K', 0x03, 0x04 };
  private static final byte [] MAGIC_UTF8_BOM = { (byte) 0xef, (byte) 0xbb, (byte) 0xbf };
  /** The zip entry name that every XLSX workbook contains, uncompressed in the headers */
  private static final byte [] ZIP_ENTRY_XLSX = "xl/workbook".getBytes (StandardCharsets.US_ASCII);
  /** ODF: the first zip entry "mimetype" (at offset 30), uncompressed, followed by its value */
  private static final byte [] ZIP_ENTRY_ODF_MIMETYPE = "mimetype".getBytes (StandardCharsets.US_ASCII);
  private static final byte [] ODS_MIMETYPE = "application/vnd.oasis.opendocument.spreadsheet".getBytes (StandardCharsets.US_ASCII);

  private final String m_sDisplayName;
  private final String [] m_aMimeTypes;

  EFacturXAttachmentFormat (@NonNull final String sDisplayName, @NonNull final String... aMimeTypes)
  {
    m_sDisplayName = sDisplayName;
    m_aMimeTypes = aMimeTypes;
  }

  private static boolean _startsWith (final byte @NonNull [] aBytes,
                                      final int nOffset,
                                      final byte @NonNull [] aPrefix)
  {
    if (aBytes.length < nOffset + aPrefix.length)
      return false;
    for (int i = 0; i < aPrefix.length; i++)
      if (aBytes[nOffset + i] != aPrefix[i])
        return false;
    return true;
  }

  private static boolean _contains (final byte @NonNull [] aBytes, final byte @NonNull [] aSearch)
  {
    for (int i = 0; i <= aBytes.length - aSearch.length; i++)
      if (_startsWith (aBytes, i, aSearch))
        return true;
    return false;
  }

  /**
   * @return The first byte of the content (after an optional UTF-8 BOM) within the sniffed range
   *         that is not white space, <code>0</code> if the range contains only white space, or
   *         <code>-1</code> if the content is not text (contains a NUL byte).
   */
  private static int _getFirstTextByte (final byte @NonNull [] aBytes)
  {
    final int nStart = _startsWith (aBytes, 0, MAGIC_UTF8_BOM) ? MAGIC_UTF8_BOM.length : 0;
    final int nEnd = Math.min (aBytes.length, nStart + TEXT_SNIFF_BYTES);
    int nFirst = 0;
    for (int i = nStart; i < nEnd; i++)
    {
      final byte b = aBytes[i];
      if (b == 0)
        return -1;
      if (nFirst == 0 && b != ' ' && b != '\t' && b != '\r' && b != '\n')
        nFirst = b & 0xff;
    }
    return nFirst;
  }

  /**
   * @return The name of the format as used in §6.4, e.g. <code>XLSX</code>.
   */
  @NonNull
  public String getDisplayName ()
  {
    return m_sDisplayName;
  }

  /**
   * @return {@code true} for the text formats whose content cannot be told apart from plain text
   *         (TXT, CSV).
   */
  public boolean isPlainText ()
  {
    return this == TXT || this == CSV;
  }

  /**
   * Check whether content of the detected format may be declared as this format. The plain text
   * formats (TXT, CSV) accept any text content, including XML and JSON.
   *
   * @param eDetected
   *        The format detected from the content. May not be {@code null}.
   * @return {@code true} if the declaration matches the content.
   */
  public boolean isMatchingContent (@NonNull final EFacturXAttachmentFormat eDetected)
  {
    if (isPlainText ())
      return eDetected.isPlainText () || eDetected == XML || eDetected == JSON;
    return this == eDetected;
  }

  /**
   * Find the format of a declared MIME type. The case and the parameters of the MIME type (e.g.
   * <code>; charset=UTF-8</code>) are ignored.
   *
   * @param sMimeType
   *        The declared MIME type. May be {@code null}.
   * @return {@code null} if the MIME type is not the one of a permitted format.
   */
  @Nullable
  public static EFacturXAttachmentFormat getFromMimeTypeOrNull (@Nullable final String sMimeType)
  {
    if (sMimeType == null)
      return null;

    String sClean = sMimeType;
    final int nParam = sClean.indexOf (';');
    if (nParam >= 0)
      sClean = sClean.substring (0, nParam);
    sClean = sClean.trim ().toLowerCase (Locale.ROOT);
    for (final EFacturXAttachmentFormat e : values ())
      for (final String sMime : e.m_aMimeTypes)
        if (sMime.equals (sClean))
          return e;
    return null;
  }

  /**
   * Detect the format of an attachment from its leading bytes. Text is detected as {@link #XML}
   * (first character <code>&lt;</code>), {@link #JSON} (first character <code>{</code> or
   * <code>[</code>) or {@link #TXT}; TXT and CSV cannot be told apart. This is a heuristic: e.g.
   * UTF-16 text is not detected as text.
   *
   * @param aBytes
   *        The content of the attachment. May not be {@code null}.
   * @return {@code null} if the content is none of the permitted formats.
   */
  @Nullable
  public static EFacturXAttachmentFormat detectOrNull (final byte @NonNull [] aBytes)
  {
    if (_startsWith (aBytes, 0, MAGIC_PDF))
      return PDF;
    if (_startsWith (aBytes, 0, MAGIC_GIF87) || _startsWith (aBytes, 0, MAGIC_GIF89))
      return GIF;
    if (_startsWith (aBytes, 0, MAGIC_TIFF_LE) || _startsWith (aBytes, 0, MAGIC_TIFF_BE))
      return TIFF;
    if (_startsWith (aBytes, 0, MAGIC_JPG))
      return JPG;
    if (_startsWith (aBytes, 0, MAGIC_OLE2))
    {
      // An OLE2 compound document - XLS is the only permitted format of that kind
      return XLS;
    }
    if (_startsWith (aBytes, 0, MAGIC_ZIP))
    {
      if (_startsWith (aBytes, 30, ZIP_ENTRY_ODF_MIMETYPE) && _contains (aBytes, ODS_MIMETYPE))
        return ODS;
      if (_contains (aBytes, ZIP_ENTRY_XLSX))
        return XLSX;
      // Another zip based format (e.g. DOCX, ODT, plain zip)
      return null;
    }
    final int nFirst = _getFirstTextByte (aBytes);
    if (nFirst < 0)
    {
      // Binary content of a format that is not permitted (e.g. PNG)
      return null;
    }
    if (nFirst == '<')
      return XML;
    if (nFirst == '{' || nFirst == '[')
      return JSON;
    // Includes empty content and white space only
    return TXT;
  }
}
