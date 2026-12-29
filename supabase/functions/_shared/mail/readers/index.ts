import type { BankReader } from "../types.ts";
import { amex } from "./amex.ts";
import { billdeskAmex } from "./billdesk_amex.ts";
import { hdfc } from "./hdfc.ts";
import { sbiCard } from "./sbi_card.ts";

/** To add a bank: a reader here, an institutions row and fixtures. */
export const bankReaders: BankReader[] = [hdfc, sbiCard, amex, billdeskAmex];
