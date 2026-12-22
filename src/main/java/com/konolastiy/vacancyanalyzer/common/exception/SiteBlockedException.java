package com.konolastiy.vacancyanalyzer.common.exception;

/** The site refuses our requests, so the crawl must stop instead of retrying. */
public class SiteBlockedException extends RuntimeException {

  public SiteBlockedException(String message) {
    super(message);
  }
}
