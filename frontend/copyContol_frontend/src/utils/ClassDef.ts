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
