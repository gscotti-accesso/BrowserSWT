package org.eclipse.swt.internal.image;

import java.io.*;
import java.nio.charset.*;
import java.util.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.DPIUtil.*;

public class SVGFileFormat extends FileFormat {

  /** The instance of the registered {@link SVGRasterizer}. */
  private static final SVGRasterizer RASTERIZER;
  static {
    SVGRasterizer                rasterizer = null;
    ServiceLoader<SVGRasterizer> loader     = ServiceLoader.load(SVGRasterizer.class, SVGFileFormat.class.getClassLoader());
    for (SVGRasterizer r : loader) {
      rasterizer = r;
      break;
    }
    RASTERIZER = rasterizer;
  }

  @Override
  boolean isFileFormat(LEDataInputStream stream) throws IOException {
    byte[] firstBytes = new byte[5];
    int    bytesRead  = stream.read(firstBytes);
    stream.unread(firstBytes);
    String header = new String(firstBytes, 0, bytesRead, StandardCharsets.UTF_8).trim();
    return header.startsWith("<?xml") || header.startsWith("<svg");
  }

  @Override
  List<ElementAtZoom<ImageData>> loadFromByteStream(int fileZoom, int targetZoom) {
    if (RASTERIZER == null) {
      SWT.error(SWT.ERROR_UNSUPPORTED_FORMAT, null, " [No SVG rasterizer found]");
    }
    if (targetZoom <= 0) {
      SWT.error(SWT.ERROR_INVALID_ARGUMENT, null, " [Cannot rasterize SVG for zoom <= 0]");
    }
    try {
      ImageData rasterizedImageData = RASTERIZER.rasterizeSVG(inputStream, 100 * targetZoom / fileZoom);
      return Collections.singletonList(new ElementAtZoom<>(rasterizedImageData, targetZoom));
    } catch (IOException e) {
      SWT.error(SWT.ERROR_INVALID_IMAGE, e);
      return Collections.emptyList();
    }
  }

  @Override
  void unloadIntoByteStream(ImageLoader loader) {
    throw new UnsupportedOperationException();
  }
}
