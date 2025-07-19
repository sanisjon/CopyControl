import type {Customer}from '../utils/ClassDef.ts'
/**
 * Generates an HTML form as a string for creating a new customer.
 * The form includes inputs for company details, contact information, and address.
 *
 * @returns {string} A string of HTML markup representing the new customer form.
 */
export function CreateCustomerForm():string {return`
   <h1>Create New Customer</h1>
    <form id="customerForm">
      <label for="companyName">Company Name</label>
      <input type="text" id="companyName" name="companyName">

      <label for="firstName">First Name</label>
      <input type="text" id="firstName" name="firstName">

      <label for="lastName">Last Name</label>
      <input type="text" id="lastName" name="lastName">

      <label for="ico">ICO</label>
      <input type="text" id="ICO" name="ico" placeholder="{8}">

      <label for="dic">DIC</label>
      <input type="text" id="DIC" name="dic" placeholder="CZ{8/10}">

      <label for="email">Email</label>
      <input type="email" id="email" name="email" required>

      <h3>Phone Number</h3>
      <div id="phone_number_div" class="box">
        <span>
          <label for="phoneNumber.countryCode">Country Code</label>
          <input type="text" id="phoneNumber.countryCode" name="phoneNumber.countryCode" placeholder="+420" required value="+420">
        </span>

        <span>
          <label for="phoneNumber.phoneNumber">Phone Number</label>
          <input type="tel" id="phoneNumber.phoneNumber" name="phoneNumber.phoneNumber" required placeholder="111222333">
        </span>

      </div>

      <h3>Address</h3>
      <div id="address_div" class="box">
        <span>
          <label for="address.street">Street</label>
          <input type="text" id="address.street" name="address.street" required>
        </span>

        <span>
          <label for="address.city">City</label>
          <input type="text" id="address.city" name="address.city" required>
        </span>

        <span>
          <label for="address.country">Country</label>
          <input type="text" id="address.country" name="address.country" required>
        </span>

        <span>
          <label for="address.postalCode">Postal Code</label>
          <input type="text" id="address.postalCode" name="address.postalCode" required>
        </span>
      </div>

      <div id="buttons_div">
        <button type="submit">Submit</button>
        <button type="button" id="closeFormButton" class="close-btn">Close</button>
      </div>
    </form>
    `
}
/**
 * Generates an HTML form as a string for updating an existing customer.
 * The form fields are pre-filled with the data from the provided `Customer` object.
 *
 * @param {Customer} customer - The customer data used to populate the form.
 * @returns {string} A string of HTML markup representing the update customer form.
 */
export function UpdateCustomerForm(customer: Customer): string {
    return `
   <h1>Update Customer</h1>
    <form id="customerForm">
      <input type="text" id="id" name="id" required value="${customer.id ?? ''}" style="display: none">
        
      <label for="companyName">Company Name</label>
      <input type="text" id="companyName" name="companyName" value="${customer.companyName ?? ''}">

      <label for="firstName">First Name</label>
      <input type="text" id="firstName" name="firstName" value="${customer.firstName ?? ''}">

      <label for="lastName">Last Name</label>
      <input type="text" id="lastName" name="lastName" value="${customer.lastName ?? ''}">

      <label for="ico">ICO</label>
      <input type="text" id="ICO" name="ico" value="${customer.ico ?? ''}">

      <label for="dic">DIC</label>
      <input type="text" id="DIC" name="dic" value="${customer.dic ?? ''}">

      <label for="email">Email</label>
      <input type="email" id="email" name="email" required value="${customer.email ?? ''}">

      <h3>Phone Number</h3>
      <div id="phone_number_div" class="box">
        <span>
          <label for="phoneNumber.countryCode">Country Code</label>
          <input type="text" id="phoneNumber.countryCode" name="phoneNumber.countryCode" placeholder="+420" required value="${customer.phoneNumber?.countryCode ?? ''}">
        </span>

        <span>
          <label for="phoneNumber.phoneNumber">Phone Number</label>
          <input type="tel" id="phoneNumber.phoneNumber" name="phoneNumber.phoneNumber" required value="${customer.phoneNumber?.phoneNumber ?? ''}">
        </span>
      </div>

      <h3>Address</h3>
      <div id="address_div" class="box">
        <span>
          <label for="address.street">Street</label>
          <input type="text" id="address.street" name="address.street" required value="${customer.address?.street ?? ''}">
        </span>

        <span>
          <label for="address.city">City</label>
          <input type="text" id="address.city" name="address.city" required value="${customer.address?.city ?? ''}">
        </span>

        <span>
          <label for="address.country">Country</label>
          <input type="text" id="address.country" name="address.country" required value="${customer.address?.country ?? ''}">
        </span>

        <span>
          <label for="address.postalCode">Postal Code</label>
          <input type="text" id="address.postalCode" name="address.postalCode" required value="${customer.address?.postalCode ?? ''}">
        </span>
      </div>

      <div id="buttons_div">
        <button type="submit" class="submit_update-btn">Update</button>
        <button type="button" id="closeFormButton" class="close-btn">Close</button>
      </div>
    </form>
    `;
}
