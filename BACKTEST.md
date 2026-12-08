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

## v2.5: Value list (what to buy)

The Buy signal says *when* a stock is breaking out. It does not say *which* stocks are worth owning. So v2.5 tests the
stock-picking methods professional investors use. Each month-end from Dec 2023 to Oct 2026, about 67 liquid stocks
(at least PKR 5m traded a day) were ranked and the top 20% bought. Each group was compared with buying all the stocks
equally. Valuation history (daily P/E and P/B) came from FinHisaab.

| Method (top 20%) | 1 month: design / check | 3 months: design / check |
|---|---|---|
| **Cheapest P/E** | **+1.7% / +1.5%** | **+6.7% / +6.0%** |
| **Cheapest P/E, max 3 per sector (the Value list)** | **+1.1% / +1.1%** | **+5.1% / +5.1%** |
| Cheapest price-to-book | +1.6% / +1.4% | +5.1% / +5.5% |
| Momentum, 12 months less the last | +2.1% / -1.8% | +6.3% / -0.1% |
| Momentum, 3 months | +2.6% / +0.6% | +3.3% / +1.6% |
| Near the 1-year high | +0.1% / +0.0% | |
| Low volatility | -0.3% / -0.4% | |
| Last month's losers | -0.7% / -0.2% | |
| Most traded | -0.5% / -1.2% | |
| Cheap P/E + momentum | +1.9% / +0.1% | +5.4% / -1.1% |
| Cheap P/E, only above the 200-EMA | +1.6% / +0.3% | +3.1% / +4.9% |

Design = Dec 2023 - Nov 2025, check = Dec 2025 - Oct 2026. On a 3-month hold the Value list gained +16.7% against +11.6%
for the average stock. From cheapest to dearest, the five P/E groups did +6.4%, -0.3%, -1.4%, -4.1% and -1.5% against
the average over 3 months.

The sector cap matters. Without it the list is mostly banks (AKBL, BOP, BAFL, NBP, BAHL), which led the 2024-25 rally.

v2.4 Buy signals by P/E group, 10 days later: cheapest 40%: 62% went up, +2.3% against the average (n 269; check year
+5.6%). Middle 30%: 52%, +1.3%. Dearest 30%: 55%, +1.6%. Loss-making: 56%, +3.7%, with large swings. So the app lists
Buy signals on cheap stocks first, but does not drop the others.

Limits:
- Stocks with a P/E under 2 drove much of the gain. Dropping them cut the 3-month edge to about +2%. Such low P/Es
  often come from a one-off profit, so the app flags them for a manual check.
- The test covers only 3 years, a period when cheap PSX stocks re-rated strongly.
- It uses 81 stocks that are still listed today. Delisted companies are missing, which flatters the results.
- It assumes FinHisaab's historical P/E only used profits already published at the time.
- Cash dividends are not included. Cheap stocks usually pay more, so they probably did a little better than shown.

In the app:
- P/E comes from the PSX company page ("P/E Ratio (TTM)") when it is available.
- Otherwise P/E = today's price / earnings per share at 2 Dec 2026 (FinHisaab).
- PSX's P/E method can differ a little from FinHisaab's.
- Position size: risk about 1% of the amount entered if the 2 x ATR stop is hit, and put at most 10% in one stock.

## v2.6: Stop-loss for the Value list

The Value list was bought each month and held 3 months, at most 3 stocks per sector: 345 trades from Dec 2023 to
Aug 2026. Each stop sells at the first close at or below the stop price.

| Stop-loss | Avg 3-month gain | Worst 10% of trades | Losses over 15% | Sold early |
|---|---|---|---|---|
| None | +16.6% | -22.0% | 37 | 0% |
| Trailing 2 x ATR (the Buy-signal stop) | +6.8% | -13.2% | 8 | 93% |
| Trailing 10% | +10.3% | -13.1% | 6 | 82% |
| Trailing 20% | +15.5% | -21.4% | 50 | 27% |
| Fixed 2 x ATR below the buying price | +13.7% | -14.9% | 12 | 45% |
| **Fixed 10% below the buying price (used)** | **+14.2%** | **-14.9%** | **11** | 36% |
| Fixed 15% | +15.2% | -19.2% | 77 | 22% |
| Fixed 20% | +15.5% | -24.0% | 55 | 14% |

Fixed 10% by period: design +15.9% (no stop +19.6%), check +10.3% (no stop +9.7%).

Trailing stops sell cheap stocks too early, because these stocks usually bounce around before they re-rate. A fixed 10%
stop gives up about 2.4 points of the average gain and cuts losses of over 15% by about 70%. With 10% of your money in
each stock, a 10% stop means each stock risks about 1% of your money.

## v2.7: Which tabs to keep

Same 10-day test as the Buy signal (one signal per stock per month, compared with the same-day average stock):

| Tab | Beat the average: design / check | Went up |
|---|---|---|
| Buy signal (4 of 4 checks) | +1.6% / +3.1% | 58% |
| Near BUY (exactly 3 of 4) | +0.6% / +0.8% | 53% |
| Top picks (top 10 by the app's score each day) | +0.1% / +0.2% | 50% |

Near BUY and Top picks gave almost no edge, so they were removed. History's BUY ON DIP did worse than the average stock
(v2.2), so the History button was removed. Broker ratings cannot be tested, so they moved into the stock's detail page
as information only. The Buy signals tab now uses the tested rule alone, without the broker filter.

The app now has three tabs:
- **Value list**: what to buy.
- **Buy signals**: breakouts, for 10-20 day trades.
- **My stocks**: replaces the watchlist. It records the buying price and date, then shows the stop-loss, profit or
  loss, and the review date. The Value plan uses a fixed 10% stop and reviews after 3 months. The Buy-signal plan uses a
  2 x ATR trailing stop and reviews after 20 trading days.

## v2.9: spec criteria (quality, Shariah, portfolio rules)

Evaluated the "PSX Equity Candidate Screening System" spec on the same data (monthly pick, 3-month hold, excess over the
equal-weight average; design Dec 2023–Nov 2025, check Dec 2025–Nov 2026).

| Rule | Design | Check | Whole period | Avg picks |
|---|---|---|---|---|
| Value list (v2.5–v2.8) | +5.08% | +5.14% | +5.10% | 10.5 |
| Spec weighted scorecard (fin 25, val 15, tech 25, liq 10) | +2.13% | −3.39% | | |
| Spec technical part alone | +0.36% | −2.67% | | |
| **Value list + ROE ≥ 10% (adopted)** | **+6.49%** | **+6.51%** | **+6.50%** (avg gain +18.1% vs +11.6%) | 8.0 |
| Value list + ROE ≥ 10%, Shariah-compliant only | +5.34% | +13.17% | +7.47% | 5.9 |
| ROE ≥ 5% / 15% / 20% | +5.65 / +8.39 / +6.35 | +5.37 / +6.81 / +14.50 | | 9.5 / 6.2 / 4.2 |

ROE in the test = (P/B)/(P/E) from weekly FinHisaab valuations; the app uses ROE from each company's latest yearly
accounts (FinHisaab, 8 Dec 2026). Shariah status could only be tested as it is today (52 of 81 stocks compliant).
The technical score and numeric sector/governance scores were not adopted. Added instead: ROE ≥ 10% filter (missing = not
rated, never a pass), Shariah switch (on by default), dividend yield as information, a pass/fail checklist with a manual
governance tick, portfolio limits (cash reserve, % per stock and sector, fees), a fewer-than-8-holdings warning, an
averaging-down reminder, and data dates with a warning after 120 days.
