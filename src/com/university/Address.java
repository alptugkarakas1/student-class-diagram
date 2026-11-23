package com.university;

/**
 * UML: Student *-- "1" Address  (composition: the address lives and dies with the student)
 */
public class Address {
    private String street;
    private String city;
    private String postalCode;
    private String country;

    public Address(String street, String city, String postalCode, String country) {
        this.street = street;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public String getStreet()     { return street; }
    public String getCity()       { return city; }
    public String getPostalCode() { return postalCode; }
    public String getCountry()    { return country; }

    @Override
    public String toString() {
        return street + ", " + postalCode + " " + city + ", " + country;
    }
}
