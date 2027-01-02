package com.malifood.app.feature.profile

import com.malifood.app.data.source.AddressDto
import com.malifood.app.data.source.ProfileDto
import com.malifood.app.feature.auth.AuthFieldError
import com.malifood.app.feature.auth.stripMalianCountryCode
import com.malifood.app.feature.auth.validateAddressForm
import com.malifood.app.feature.auth.validateProfileInfoForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileAndAddressTest {

    @Test
    fun stripMalianCountryCode_removesPrefixAndSpaces() {
        assertEquals("70123456", stripMalianCountryCode("+22370123456"))
        assertEquals("70123456", stripMalianCountryCode("+223 70 12 34 56"))
        assertEquals("70123456", stripMalianCountryCode("70123456"))
    }

    @Test
    fun validateProfileInfoForm_checksNameAndMalianPhone() {
        assertFalse(validateProfileInfoForm("Awa Diallo", "70 12 34 56").hasErrors)

        val invalid = validateProfileInfoForm("  ", "1234")
        assertEquals(AuthFieldError.REQUIRED, invalid.fullNameError)
        assertEquals(AuthFieldError.INVALID_PHONE, invalid.phoneError)
    }

    @Test
    fun validateAddressForm_checksRequiredLabelAndAddress() {
        assertFalse(validateAddressForm("Maison", "Rue 312").hasErrors)

        val invalid = validateAddressForm("", "   ")
        assertEquals(AuthFieldError.REQUIRED, invalid.labelError)
        assertEquals(AuthFieldError.REQUIRED, invalid.addressError)
    }

    @Test
    fun dtos_mapToDomainCleanly() {
        val profile = ProfileDto(
            id = "u1",
            fullName = "Awa Diallo",
            phone = "+22370123456",
            role = "client"
        ).toDomain()
        assertEquals("u1", profile.id)
        assertEquals("client", profile.role)

        val address = AddressDto(
            id = "a1",
            userId = "u1",
            label = "Maison",
            address = "Rue 312",
            neighborhood = "   ",
            isDefault = true
        ).toDomain()
        assertNull(address.neighborhood)
        assertTrue(address.isDefault)
    }
}
