
package com.startupcrm.backend.contact.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.startupcrm.backend.contact.ContactType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class ContactRequestValidationTest {

        private static ValidatorFactory validatorFactory;
        private static Validator validator;

        @BeforeAll
        static void setUpValidator() {
                validatorFactory = Validation.buildDefaultValidatorFactory();
                validator = validatorFactory.getValidator();
        }

        @AfterAll
        static void closeValidatorFactory() {
                validatorFactory.close();
        }

        @Test
        void acceptsValidContactCreationRequest() {
                ContactCreateRequest request = new ContactCreateRequest(
                                "Maria",
                                "Lopez",
                                "maria@example.com",
                                "+5491112345678",
                                "Acme",
                                "Interesada en el producto",
                                ContactType.LEAD,
                                1L,
                                null,
                                List.of(1L));

                assertThat(validator.validate(request)).isEmpty();
        }

        @Test
        void rejectsMissingNameTypeAndStage() {
                ContactCreateRequest request = new ContactCreateRequest(
                                " ",
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                0L,
                                null,
                                null);

                Set<ConstraintViolation<ContactCreateRequest>> violations = validator.validate(request);

                assertThat(violations)
                                .extracting(violation -> violation.getPropertyPath().toString())
                                .contains("firstName", "type", "funnelStageId");
        }

        @Test
        void rejectsMalformedEmailAndInvalidAssignee() {
                ContactCreateRequest request = new ContactCreateRequest(
                                "Maria",
                                "Lopez",
                                "not-an-email",
                                null,
                                null,
                                null,
                                ContactType.CUSTOMER,
                                1L,
                                -4L,
                                List.of());

                Set<ConstraintViolation<ContactCreateRequest>> violations = validator.validate(request);

                assertThat(violations)
                                .extracting(violation -> violation.getPropertyPath().toString())
                                .contains("email", "assignedToUserId");
        }

        @Test
        void acceptsPartialUpdateWithNullFields() {
                ContactUpdateRequest request = new ContactUpdateRequest(
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null);

                assertThat(validator.validate(request)).isEmpty();
        }

        @Test
        void rejectsInvalidValuesOnUpdate() {
                ContactUpdateRequest request = new ContactUpdateRequest(
                                null,
                                null,
                                "not-an-email",
                                null,
                                null,
                                null,
                                null,
                                -1L,
                                -2L,
                                List.of(-3L));

                assertThat(validator.validate(request))
                                .extracting(violation -> violation.getPropertyPath().toString())
                                .contains("email", "funnelStageId", "assignedToUserId");
        }
}S