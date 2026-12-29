/**
 * Invented emails that follow each bank's wording. Every name, number, amount and date here is made
 * up: this repository is public.
 */
const page = (body: string) =>
  `<html><head><title>Alert</title><style>td { width: 600px }</style></head><body>
  <!-- layout --><table><tr><td>Get Rs.5,000 off with our new offer</td></tr><tr><td>${body}</td></tr>
  <tr><td>Earn &#8377;999 cashback. T&amp;C apply.</td></tr></table></body></html>`;

export const fixtures = {
  hdfcCreditCard: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "Dear Customer,<br>We would like to inform you that Rs. 412.50 has been debited from your " +
        "HDFC Bank Credit Card ending 1234 towards BLUEBIRD CAFE PVT LTD on 05 Mar, 2026 at 18:30:05.",
    ),
  },
  hdfcDebitCard: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "Rs.1299.00 is debited from your HDFC Bank Debit Card ending <b>5678</b> at " +
        "PTM*GREEN LEAF FOODS PRI on 07 Mar, 2026 at 09:15:00.",
    ),
  },
  hdfcDebitCardThankYou: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "Thank you for using HDFC Bank Debit Card ending with 5678 for Rs. 2450.75 at " +
        "EXAMPLE.DEV on 08-03-2026 23:59:59.",
    ),
  },
  hdfcForexNotice: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "Your HDFC Bank Debit Card ending in XX5678 was used for an international purchase of " +
        "INR 2450.75 on 08/03/2026 at EXAMPLE.DEV.</td></tr><tr><td>Forex Markup Fee applies.",
    ),
  },
  hdfcUpi: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "Rs.150.00 is debited from your account ending 9012 towards VPA *****0000@okbank " +
        "(ASHA EXAMPLE) on 09-03-26.<br>UPI transaction reference no.: 100000000001.",
    ),
  },
  hdfcImps: {
    from: "alerts@hdfcbank.bank.in",
    html: page(
      "INR 1,37,500.00 has been debited from your account ending xxxxxxxxxx9012 on 10-03-26 and " +
        "credited to the account ending xxxxxxxxxx3456 via IMPS.<br>IMPS Reference No: " +
        "100000000002<br>Available Balance: INR 2,00,000.00",
    ),
  },
  sbiCard: {
    from: "onlinesbicard@sbicard.com",
    html: page(
      "This is to inform you that,Rs.640.00 spent on your SBI Credit Card ending 4321 at " +
        "BLUEBIRDCAFEPVTLTD on 11/03/26. Trxn. not done by you?",
    ),
  },
  sbiCardReversal: {
    from: "onlinesbicard@sbicard.com",
    html: page(
      "This is to inform you that,</p>Rs.75.00 has been credited to your credit card ending with " +
        "4321 as reversal of UPI trxn. dated 13-03-26 at CORNER MART (UPI Ref No. 100000000003) " +
        "- SBI Card . If you have not authorized this transaction please contact us.",
    ),
  },
  amexSpend: {
    from: "donotreply@communication.americanexpress.co.in",
    html: page(
      "&#847; &shy; &#847; A transaction has been initiated on your Card.</td></tr><tr><td>" +
        "Account ending: 7001</td></tr><tr><td>Date:</td></tr><tr><td>12-03-2026</td></tr>" +
        "<tr><td>Merchant:</td></tr><tr><td>CORNER MART PRI</td></tr><tr><td>Amount:</td></tr>" +
        "<tr><td>INR 875.20",
    ),
  },
  amexBill: {
    from: "donotreply@communication.americanexpress.co.in",
    html: page(
      "Account ending: 7001<br>Please pay &#8377;18,400.00 by 25 March 2026.</td></tr><tr><td>" +
        "Minimum amount due<sup>1</sup></td></tr><tr><td>&#8377;920.00</td></tr><tr><td>" +
        "Total amount due</td></tr><tr><td>&#8377;18,400.00</td></tr><tr><td>" +
        "Payment due date</td></tr><tr><td>25 March 2026",
    ),
  },
  billdeskAmex: {
    from: "cardnet@billdesk.in",
    html: page(
      "Thank you for your American Express&reg; Card bill payment.</td></tr><tr><td>" +
        "Last 5 digits of your Card: xxxx xxxx xxxx 17001<br>Payment Amount (INR): 18400.00<br>" +
        "Payment Date: 21st March 2026<br>Payment Through: HDFC UPI<br>" +
        "Transaction Identification Number: EXAMPLE0001",
    ),
  },
};

export const institutions = [
  { parserKey: "hdfc", senderAddresses: ["alerts@hdfcbank.bank.in"] },
  { parserKey: "sbi_card", senderAddresses: ["onlinesbicard@sbicard.com"] },
  { parserKey: "amex", senderAddresses: ["donotreply@communication.americanexpress.co.in"] },
  { parserKey: "billdesk_amex", senderAddresses: ["cardnet@billdesk.in"] },
];
