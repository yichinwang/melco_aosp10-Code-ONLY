/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class CSVReader implements Closeable {
    private BufferedReader br;
    private static final String DEFAULT_SEPARATOR = ",";

    public CSVReader(Reader reader) {
        this.br = (reader instanceof BufferedReader ? (BufferedReader) reader :
                new BufferedReader(reader));
    }

    public List<String[]> readAll() throws IOException {
        List<String[]> allElements = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            String[] nextLineAsElement = line.trim().split(DEFAULT_SEPARATOR, -1);
            allElements.add(nextLineAsElement);
        }
        return allElements;
    }

    @Override
    public void close() throws IOException {
        br.close();
    }
}
