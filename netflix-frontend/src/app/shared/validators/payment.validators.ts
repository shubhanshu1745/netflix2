/**
 * Payment Form Validators
 * Custom validators for payment form fields
 * 
 * Requirements: 2.1, 2.2, 2.3, 2.4
 */
import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * Validates card number has exactly 16 digits (ignoring spaces/dashes)
 * 
 * Property 2: Payment Form Validation - Card Number
 * For any string input as card number, the validation SHALL pass if and only if 
 * the string contains exactly 16 digits (ignoring spaces/dashes).
 * 
 * Validates: Requirements 2.1
 */
export function cardNumberValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value) {
      return null; // Let required validator handle empty values
    }
    
    const value = control.value as string;
    // Remove spaces and dashes, then check for exactly 16 digits
    const digitsOnly = value.replace(/[\s-]/g, '');
    const isValid = /^\d{16}$/.test(digitsOnly);
    
    return isValid ? null : { cardNumber: { message: 'Card number must contain exactly 16 digits' } };
  };
}

/**
 * Validates expiry date matches MM/YY format and is not expired
 * 
 * Property 4: Payment Form Validation - Expiry Date
 * For any string input as expiry date, the validation SHALL pass if and only if:
 * - The format matches MM/YY
 * - The month is between 01 and 12
 * - The date is not in the past
 * 
 * Validates: Requirements 2.2
 */
export function expiryDateValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value) {
      return null; // Let required validator handle empty values
    }
    
    const value = control.value as string;
    
    // Check format MM/YY
    const formatMatch = /^(\d{2})\/(\d{2})$/.exec(value);
    if (!formatMatch) {
      return { expiryDate: { message: 'Expiry date must be in MM/YY format' } };
    }
    
    const month = parseInt(formatMatch[1], 10);
    const year = parseInt(formatMatch[2], 10);
    
    // Validate month is between 01 and 12
    if (month < 1 || month > 12) {
      return { expiryDate: { message: 'Month must be between 01 and 12' } };
    }
    
    // Check if not expired (compare with current date)
    const now = new Date();
    const currentYear = now.getFullYear() % 100; // Get last 2 digits
    const currentMonth = now.getMonth() + 1; // getMonth() is 0-indexed
    
    // Card is expired if year is in the past, or same year but month is in the past
    if (year < currentYear || (year === currentYear && month < currentMonth)) {
      return { expiryDate: { message: 'Card has expired' } };
    }
    
    return null;
  };
}

/**
 * Validates CVV has exactly 3 or 4 digits
 * 
 * Property 3: Payment Form Validation - CVV
 * For any string input as CVV, the validation SHALL pass if and only if 
 * the string contains exactly 3 or 4 digits.
 * 
 * Validates: Requirements 2.3
 */
export function cvvValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value) {
      return null; // Let required validator handle empty values
    }
    
    const value = control.value as string;
    const isValid = /^\d{3,4}$/.test(value);
    
    return isValid ? null : { cvv: { message: 'CVV must be 3 or 4 digits' } };
  };
}

/**
 * Validates cardholder name is not empty (after trimming whitespace)
 * 
 * Validates: Requirements 2.4
 */
export function cardholderNameValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value) {
      return null; // Let required validator handle empty values
    }
    
    const value = (control.value as string).trim();
    const isValid = value.length > 0;
    
    return isValid ? null : { cardholderName: { message: 'Cardholder name is required' } };
  };
}
