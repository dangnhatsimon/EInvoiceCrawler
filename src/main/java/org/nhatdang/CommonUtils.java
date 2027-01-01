package org.nhatdang;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CommonUtils {
    private static final Logger logger = LogManager.getLogger(CommonUtils.class);

    public static LocalDate GetValidatedDate(String date, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        try{
            LocalDate parsedDate = LocalDate.parse(date, formatter);
            logger.info("Successfully parsed date: {}", date);
            return parsedDate;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format entered: '" + date + "'. Please strictly use DD/MM/YYYY.");
        }
    }
}
