package com.wipro.candidate.util;

public class SubjectNotAttemptedException extends Exception {
    String msg;

    public SubjectNotAttemptedException(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return msg;
    }
}