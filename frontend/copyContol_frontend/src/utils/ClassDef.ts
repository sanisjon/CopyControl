interface Address {
    street: string;
    city: string;
    postalCode: string;
    country: string;
}

interface PhoneNumber {
    countryCode: number; // Číslo (např. 420)
    phoneNumber: number; // Číslo (např. 111222330)
}

export interface Customer {
    id: number;
    companyName: string;
    firstName: string | null; // Prázdné hodnoty jsou reprezentovány jako null
    lastName: string | null;
    address: Address;
    email: string;
    phoneNumber: PhoneNumber;
    dic: string;
    ico: string;
}

export interface Printer {
    brand: string;
    modelName: string;
    bwPricePerCopy: number;
    colorPricePerCopy: number;
    identificationOfPrinter: string | null;
    numOfBWCopy: number;
    currentNumOfBWCopy: number;
    numOfColorCopy: number;
    currentNumOfColorCopy: number;
    rentPrice: number;
    serialNumber: string;
    ipAddress: string | null;
    cyanTonerLevel: number;
    magentaTonerLevel: number;
    yellowTonerLevel: number;
    blackTonerLevel: number;
    lastUpdated: string|null;
}
export interface Invoice {
    id: number | null;

    actual: boolean | null;
    invoiceNumber: number | null;
    dateOfCreation: string | null;
    isPaid: boolean | null;
    totalPrice: number | null;
    quarterYear: string | null;
    customer: string|null;
    sent: boolean
}
export interface PrinterStateDTO{
    brand: string|null;
    modelName: string|null;

    identificationOfPrinter: string | null;

    numOfBWCopy: number;
    currentNumOfBWCopy: number;
    numOfColorCopy: number;
    currentNumOfColorCopy: number;

    pricePerBwCopy: number;
    pricePerColorCopy: number;
    rentPrice: number;
    serialNumber: string;
}
export interface Report{
    id: number,
    customerName: String,
    customerId: number|null,
    report: string | null,
    time: string |null,
}
