package com.example.bookmark.exception;

public class BookmarkNotFoundException extends RuntimeException {

    public BookmarkNotFoundException(String message) {
        super(message);
    }
}
