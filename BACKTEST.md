# Back-test of the PSX Agent signals

Daily prices from FinHisaab (adjusted for bonus issues and splits, not for dividends), 75 of the app's 81 stocks
(6 had too little history), signals from Sep 2023 to Nov 2026. Same formulas as the app: 200-day EMA, Wilder RSI 14,
volume against the previous 20-day average, green day = close above open. One signal per stock per 10 days.
Trading costs are not included.

Average price change 10 trading days after the signal, and share of signals where the price was higher:

| Signal | Dec 23 - Nov 24 | Dec 24 - Nov 25 | Dec 25 - Nov 26 | All (count, 10 days) | 20 days |
|---|---|---|---|---|---|
| Any stock, any day (baseline) | +3.3%, 58% | +1.8%, 53% | +0.8%, 47% | 56,597: +2.0%, 53% | +4.2% |
| Rules BUY (all 3 factors) | +1.5%, 59% | +1.0%, 53% | -4.0%, 31% | 177: -0.2%, 49% | +2.3% |
| Rules SELL | +4.8%, 58% | +2.8%, 54% | +1.8%, 44% | 94: +3.1%, 51% | +9.3% |
| History BUY ON DIP | +2.1%, 54% | +1.5%, 52% | -0.5%, 40% | 2,237: +1.1%, 50% | +2.8% |
| Rules BUY + History BUY ON DIP | +1.8%, 57% | +1.0%, 52% | -4.0%, 34% | 144: 0.0%, 49% | +2.9% |
| Volume >= 1.5x on an up day | +4.1%, 58% | +2.3%, 52% | +1.9%, 50% | 7,248: +2.9%, 54% | +5.9% |
| Above EMA, RSI 50-70, volume up day | +3.4%, 56% | +2.5%, 53% | +1.6%, 50% | 1,757: +2.5%, 53% | +5.0% |

Findings
- Rules BUY was below the average stock in every year. History BUY ON DIP too.
- After a Rules SELL, prices rose more than average, so the Sell rule does not work either.
- Only "volume at least 1.5x on an up day" beat the average in every year, by about 1% over 10 days, before costs.
- Expert ratings could not be tested (no record of past ratings).
- Limits: one market, about 3 years, mostly rising; signals often cluster on the same days.

## New Buy rule (v2.3)

Built on Dec 2023 - Nov 2025 only, then checked on Dec 2025 - Nov 2026, which was not used to design it.
Results are measured against the average of all stocks on the same day ("beat average"), so market swings cancel out.

Rule: price above its 200-day EMA, close within 2% of its highest close of the past 250 sessions, and volume at
least 1.5x the 20-day average on a green day (close above open).

| | Design years: beat average, 10 days | Check year: beat average, 10 days | Check year: 20 days |
|---|---|---|---|
| Old 3-Factor Buy rule | -0.9% | -2.0% | -1.8% |
| Volume up day only | +0.4% | +0.2% | +0.5% |
| **New rule** | **+1.6%** (615 signals) | **+2.5%** (153 signals) | **+3.5%** |

- Beat the same-day average in all 6 half-years from Dec 2023 to Nov 2026.
- Whole period: +3.5% average after 10 days (56% went up) against +1.7% for any stock (51%); 765 signals.
- Works across "within 0-3% of the high"; 2% is used because the live app estimates the 1-year high.
- History BUY ON DIP never agreed with this rule, and the rule did best when History said AVOID, so History is now
  information only. The Sell rule and four alternative Sell rules gave mixed results; Sell is unchanged and flagged.
- The app's own code finds the same 1,767 signal days on this data as the back-test script.
- Only 56% of signals went up: use a stop-loss and spread money. Costs (about 0.5%) are not included.

## v2.4: MACD check, stop-loss and information-only indicators

Ideas from the user's indicator table and two technical-analysis documents were tested the same way (designed on
Dec 2023 - Nov 2025, checked on Dec 2025 - Nov 2026, against the same-day average stock, 10 days):

| Rule | Design | Check |
|---|---|---|
| **v2.3 + MACD line above signal line (now the Buy rule)** | **+1.9%** | **+3.1%** |
| v2.3 | +1.7% | +2.5% |
| Near 52-week high, top 12-week gainers | +2.0% | +1.1% |
| Golden cross 50/200 | +1.8% | +2.1% (rare, under half went up) |
| OBV at a new high with price | +0.6% | +0.6% |
| RSI > 50 rising, MACD rising, above middle band | +0.6% | +0.7% |
| RSI 30-45 rising | -0.2% | -0.2% |
| Price > 50-EMA > 200-EMA (alone) | +0.1% | +0.1% |
| Stochastic crossing up through 20 | -0.8% | -0.3% |
| Bollinger lower band + green day | +1.0% | -1.0% |
| Lower band + RSI < 25 | +1.6% | -0.6% |
| RSI bullish divergence | +0.1% | -0.5% |
| Bullish engulfing / hammer / Volume RSI | about 0 | about 0 |
| v2.3 + "avoid RSI over 70" | +1.0% | -0.8% |

Whole period for the new rule: 677 signals, +3.7% after 10 days (57% went up) against +1.7% for any stock.

Stop-loss, v2.3 + MACD signals held up to 20 days (672 trades): no stop +6.3% average, worst 10% of trades -19.7%,
89 losses over 10%. Trailing stop 2 x ATR14 below the highest close: +4.1%, worst 10% -12.5%, 47 losses over 10%.
The app shows a stop 2 x ATR below today's price on every stock.

Checks: the app's code finds the same 1,554 signal days as the back-test script. Starting values are exact at the
2 Dec 2026 close; rolling them forward day by day with real quotes matched exact MACD, 50-EMA, Bollinger %B,
Stochastic, ATR, RSI and 200-EMA values with no error over 8 sessions.
