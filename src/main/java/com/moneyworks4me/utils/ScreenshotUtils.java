package com.moneyworks4me.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtils {

    private ScreenshotUtils() { }

    public static byte[] asBytes(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    /** Saves a PNG into /screenshots and returns its path. */
    public static Path saveToFile(WebDriver driver, String name) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path target = Paths.get("screenshots", name.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + stamp + ".png");
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, asBytes(driver));
        } catch (IOException e) {
            throw new RuntimeException("Could not save screenshot", e);
        }
        return target;
    }
}
