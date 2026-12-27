package finalProject.controllers;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TradingSessionTest {
    private static final double EPSILON = 1e-9;

    private static MarketData.Bar bar(double close) {
        return new MarketData.Bar(close, 100, close, close, 50, 50, 0, 0);
    }

    private static TradingSession session(double... quotes) {
        List<MarketData.Bar> bars = new ArrayList<>();
        // The first tradeable quote is row 100.
        for (int i = 1; i < 100; i++) bars.add(bar(i));
        for (double quote : quotes) bars.add(bar(quote));
        return new TradingSession(bars, 1000.0);
    }

    private static void assertFlat(TradingSession session, double expectedCash) {
        assertEquals(expectedCash, session.cash(), EPSILON);
        assertEquals(0, session.shares());
        assertEquals(0.0, session.position(), EPSILON);
        assertEquals(0.0, session.profit(), EPSILON);
        assertEquals(0.0, session.percent(), EPSILON);
    }

    @Test
    void zoomOnlyChangesVisibleHistoryAndNeverTheExecutionPrice() {
        TradingSession s = session(104, 105, 106);
        assertEquals(100, s.row());
        assertEquals(100, s.window(150).size());
        assertEquals(List.of(bar(98), bar(99), bar(104)), s.window(3));
        assertEquals(List.of(bar(104)), s.window(1));
        assertEquals(104.0, s.price(), EPSILON);
        s.buy();
        assertEquals(896.0, s.cash(), EPSILON);
        assertEquals(104.0, s.position(), EPSILON);

        assertTrue(s.advance());
        assertEquals(101, s.window(150).size());
        assertEquals(List.of(bar(104), bar(105)), s.window(2));
        assertEquals(105.0, s.price(), EPSILON);
        s.sell();
        assertFlat(s, 1001.0);
    }

    @Test
    void shortFileStartsAtItsFinalAvailableRow() {
        List<MarketData.Bar> bars = List.of(bar(10), bar(20), bar(30));
        TradingSession s = new TradingSession(bars, 250.0);
        assertEquals(3, s.row());
        assertEquals(bars, s.window(100));
        assertEquals(List.of(bar(20), bar(30)), s.window(2));
        assertEquals(30.0, s.price(), EPSILON);
        assertFalse(s.hasNext());
        assertFalse(s.advance());
        assertFlat(s, 250.0);
    }

    @Test
    void reachingTheLastQuoteDoesNotWrapOrAdvancePastIt() {
        TradingSession s = session(25, 27);
        assertTrue(s.hasNext());
        s.buy();
        s.advance();
        assertFalse(s.hasNext());
        assertFalse(s.advance());
        assertEquals(101, s.row());
        assertEquals(27.0, s.price(), EPSILON);
        assertEquals(2.0, s.profit(), EPSILON);
        s.sell();
        assertFlat(s, 1002.0);
    }

    @Test
    void sellingOneShareKeepsTheAverageCostOfTheRemainingLongPosition() {
        TradingSession s = session(20, 30, 35, 22);
        s.buy();
        s.advance();
        s.buy();
        assertEquals(2, s.shares());
        assertEquals(950.0, s.cash(), EPSILON);
        assertEquals(50.0, s.position(), EPSILON);
        assertEquals(10.0, s.profit(), EPSILON);
        assertEquals(20.0, s.percent(), EPSILON);

        s.advance();
        s.sell();
        assertEquals(1, s.shares());
        assertEquals(985.0, s.cash(), EPSILON);
        assertEquals(25.0, s.position(), EPSILON);
        assertEquals(10.0, s.profit(), EPSILON);
        assertEquals(40.0, s.percent(), EPSILON);

        s.advance();
        assertEquals(-3.0, s.profit(), EPSILON);
        assertEquals(-12.0, s.percent(), EPSILON);
        s.sell();
        assertFlat(s, 1007.0);
    }

    @Test
    void aNewShortHasNoLossAtTheEntryPrice() {
        TradingSession s = session(25.73);
        s.sell();
        assertEquals(0.0, s.profit());
        assertEquals(0.0, s.percent());
    }

    @Test
    void coveringAShortUsesSignedCostAndAbsoluteCostForReturns() {
        TradingSession s = session(40, 60, 30, 55);
        s.sell();
        s.advance();
        s.sell();
        assertEquals(-2, s.shares());
        assertEquals(1100.0, s.cash(), EPSILON);
        assertEquals(-100.0, s.position(), EPSILON);
        assertEquals(-20.0, s.profit(), EPSILON);
        assertEquals(-20.0, s.percent(), EPSILON);

        s.advance();
        s.buy();
        assertEquals(-1, s.shares());
        assertEquals(1070.0, s.cash(), EPSILON);
        assertEquals(-50.0, s.position(), EPSILON);
        assertEquals(20.0, s.profit(), EPSILON);
        assertEquals(40.0, s.percent(), EPSILON);

        s.advance();
        assertEquals(-5.0, s.profit(), EPSILON);
        assertEquals(-10.0, s.percent(), EPSILON);
        s.buy();
        assertFlat(s, 1015.0);
    }
}
