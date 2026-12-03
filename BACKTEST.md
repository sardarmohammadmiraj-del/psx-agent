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
