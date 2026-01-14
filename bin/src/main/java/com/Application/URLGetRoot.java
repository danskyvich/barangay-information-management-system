package com.Application;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class URLGetRoot {
    public URL transfer(String path) throws MalformedURLException {
        URL url = new File(path).toURI().toURL();
        return url;
    }
}
