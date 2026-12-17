package com.wowsm.common

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.core.MethodParameter
import org.springframework.http.HttpStatus
import org.springframework.validation.BeanPropertyBindingResult
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException

class GlobalExceptionHandlerTest {
    private val handler = GlobalExceptionHandler()

    @Test
    fun `api exception maps status and message`() {
        val response = handler.handleApi(ApiException(HttpStatus.NOT_FOUND, "missing"))
        assertEquals(404, response.statusCode.value())
        assertEquals("missing", response.body?.message)
        assertEquals("Not Found", response.body?.error)
    }

    @Test
    fun `validation exception joins field errors`() {
        val target = Any()
        val binding = BeanPropertyBindingResult(target, "request")
        binding.addError(FieldError("request", "username", "must not be blank"))
        binding.addError(FieldError("request", "password", "too short"))
        val method = GlobalExceptionHandlerTest::class.java.getDeclaredMethod("dummyMethod", String::class.java)
        val parameter = MethodParameter(method, 0)
        val ex = MethodArgumentNotValidException(parameter, binding)

        val response = handler.handleValidation(ex)
        assertEquals(400, response.statusCode.value())
        assertTrue(response.body?.message!!.contains("username: must not be blank"))
        assertTrue(response.body?.message!!.contains("password: too short"))
    }

    @Test
    fun `validation with only global errors returns generic message`() {
        val binding = BeanPropertyBindingResult(Any(), "request")
        binding.addError(org.springframework.validation.ObjectError("request", "invalid"))
        val method = GlobalExceptionHandlerTest::class.java.getDeclaredMethod("dummyMethod", String::class.java)
        val ex = MethodArgumentNotValidException(MethodParameter(method, 0), binding)

        val response = handler.handleValidation(ex)
        assertEquals("Validation error", response.body?.message)
    }

    @Test
    fun `illegal argument maps to 400`() {
        val response = handler.handleIllegal(IllegalArgumentException("bad input"))
        assertEquals(400, response.statusCode.value())
        assertEquals("bad input", response.body?.message)
    }

    @Test
    fun `generic exception maps to 500`() {
        val response = handler.handleGeneric(RuntimeException())
        assertEquals(500, response.statusCode.value())
        assertEquals("Unexpected error", response.body?.message)
    }

    @Test
    fun `generic exception keeps message when present`() {
        val response = handler.handleGeneric(RuntimeException("boom"))
        assertEquals(500, response.statusCode.value())
        assertEquals("boom", response.body?.message)
    }

    @Suppress("unused")
    private fun dummyMethod(value: String) = value
}
