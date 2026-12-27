package finalProject.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class MarketDataTest {
    private static final String HEADER = "Close,Volume,average10,average30,RSI5,RSI10,MACD1216,指標線\n";
    private static final String ROW = "10,100,9,8,61,55,-0.2,0.1";

    @TempDir
    Path temp;

    @Test
    void loadsBothCompleteClasspathSamples() throws IOException {
        var first = MarketData.sample("0056.csv");
        var second = MarketData.sample("0056www.csv");
        assertEquals(2801, first.size());
        assertEquals(2780, second.size());
        assertEquals(26.040001, first.get(0).close());
        assertEquals(22.74, second.get(0).close());
        var last = new MarketData.Bar(25.700001, 25266000, 26.48, 27.01, 25.53, 20.06, -0.23, -0.02);
        assertEquals(last, first.get(first.size() - 1));
        assertEquals(last, second.get(second.size() - 1));
    }

    @Test
    void onlyPackagedSampleNamesAreAccepted() {
        assertThrows(IOException.class, () -> MarketData.sample("../data/0056.csv"));
        assertThrows(IOException.class, () -> MarketData.sample("other.csv"));
    }

    @Test
    void readsExternalUtf8FileWithBomWhitespaceAndLargeVolume() throws IOException {
        Path file = Files.writeString(temp.resolve("行情 data.csv"),
                "\uFEFF" + HEADER + " \r\n" + ROW + "\n 11, 3000000000 ,10,9,60,50,0,0\r\n\n");
        assertEquals(List.of(new MarketData.Bar(10, 100, 9, 8, 61, 55, -0.2, 0.1),
                new MarketData.Bar(11, 3000000000L, 10, 9, 60, 50, 0, 0)), MarketData.load(file));
    }

    @Test
    void requiresHeaderAndAtLeastOneRow() throws IOException {
        reject("", 1);
        reject(HEADER, 2);
        reject(ROW + "\n" + ROW, 1);
        reject("Close,Volume\n" + ROW, 1);
    }

    @Test
    void rejectsReorderedOrDuplicateColumnsBeforeReadingPrices() throws IOException {
        reject(HEADER.replace("Close,Volume", "Volume,Close") + ROW, 1);
        reject("\n" + HEADER.replace("RSI5", "RSI10") + ROW, 2);
        reject(HEADER.replace("average10,average30", "average30,average10") + ROW, 1);
    }

    @Test
    void acceptsDocumentedEnglishHeaderAndIgnoresCaseAndOuterWhitespace() throws IOException {
        Path file = Files.writeString(temp.resolve("prices.csv"),
                " CLOSE ,volume,average10,average30,RSI5,RSI10,MACD1216,Signal\n" + ROW);
        assertEquals(10, MarketData.load(file).get(0).close());
    }

    @Test
    void reportsPhysicalLineOfMalformedRowsEvenAfterBlankLines() throws IOException {
        for (String row : List.of("1,2", ROW + ",0", "1,2,3,4,5,6,7,",
                "1,2,3,x,5,6,7,8", "1,2.5,3,4,5,6,7,8")) {
            reject(HEADER + ROW + "\n\n" + row, 4);
        }
    }

    @Test
    void rejectsInvalidPricesVolumesAndNonFiniteIndicators() throws IOException {
        for (String row : List.of("0,1,2,3,4,5,6,7", "-1,1,2,3,4,5,6,7", "1,-1,2,3,4,5,6,7",
                "NaN,1,2,3,4,5,6,7", "1,1,2,3,4,Infinity,6,7", "1,1,2,3,4,5,6,-1e400")) {
            reject(HEADER + row, 2);
        }
    }

    private void reject(String csv, int line) throws IOException {
        Path file = Files.writeString(temp.resolve("bad.csv"), csv);
        IOException error = assertThrows(IOException.class, () -> MarketData.load(file));
        assertTrue(error.getMessage().contains("line " + line + ":"), error::getMessage);
    }
}
