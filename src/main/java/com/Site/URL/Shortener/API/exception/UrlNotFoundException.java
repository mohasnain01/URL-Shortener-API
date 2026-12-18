package com.Site.URL.Shortener.API.exception;

public class UrlNotFoundException  extends RuntimeException{
    public UrlNotFoundException(String message) {
        super(message);
    }
}
