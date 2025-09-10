package com.vgs;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.browser.Browser;

public class SimpleSWTBrowser {

  // • SWT ≤ 4.10: Uses Internet Explorer (IE) engine on Windows.
  // • SWT ≥ 4.11: Can use Edge (WebView2) if installed, otherwise falls back to
  // IE.
  public static void main(String[] args) {
    Display display = new Display();
    Shell   shell   = new Shell(display);
    shell.setText("SWT Browser Example");
    shell.setSize(1024, 768);

    Browser browser = new Browser(shell, SWT.NONE);
    browser.setBounds(0, 0, 1024, 768);
    browser.setUrl("https://html5test.com");

    shell.open();
    while (!shell.isDisposed()) {
      if (!display.readAndDispatch()) {
        display.sleep();
      }
    }
    display.dispose();
  }
}