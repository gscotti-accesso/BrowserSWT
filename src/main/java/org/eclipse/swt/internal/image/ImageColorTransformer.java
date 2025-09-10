package org.eclipse.swt.internal.image;

import org.eclipse.swt.graphics.RGBA;

public interface ImageColorTransformer {
  RGBA adaptPixelValue(int red, int green, int blue, int alpha);
}
