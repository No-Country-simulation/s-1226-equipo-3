package com.startupcrm.backend.channel.mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

import com.startupcrm.backend.channel.ChannelType;
import com.startupcrm.backend.channel.OutboundMessage;
import com.startupcrm.backend.channel.ProviderResponse;
import com.startupcrm.backend.channel.ProviderStatus;

class MockChannelProviderTest {

	private final OutboundMessage emailMessage = new OutboundMessage(
			"maria@example.com",
			"Hola, Maria. ¿Podemos coordinar una llamada?");
	private final OutboundMessage whatsAppMessage = new OutboundMessage(
			"+5491112345678",
			"Hola, Maria. ¿Podemos coordinar una llamada?");

	@Test
	void emailMockAcceptsMessageWithoutExternalDelivery() {
		ProviderResponse response = new EmailMockChannelProvider().send(emailMessage);

		assertThat(response.channel()).isEqualTo(ChannelType.EMAIL);
		assertThat(response.status()).isEqualTo(ProviderStatus.ACCEPTED);
		assertThat(response.providerMessageId()).startsWith("mock-email-");
		assertThat(response.errorMessage()).isNull();
	}

	@Test
	void whatsappMockAcceptsMessageWithoutExternalDelivery() {
		ProviderResponse response = new WhatsAppMockChannelProvider().send(whatsAppMessage);

		assertThat(response.channel()).isEqualTo(ChannelType.WHATSAPP);
		assertThat(response.status()).isEqualTo(ProviderStatus.ACCEPTED);
		assertThat(response.providerMessageId()).startsWith("mock-whatsapp-");
		assertThat(response.errorMessage()).isNull();
	}

	@Test
	void createsAValidRejectedProviderResponse() {
		ProviderResponse response = ProviderResponse.rejected(
				ChannelType.WHATSAPP,
				"Recipient unavailable");

		assertThat(response.channel()).isEqualTo(ChannelType.WHATSAPP);
		assertThat(response.status()).isEqualTo(ProviderStatus.REJECTED);
		assertThat(response.providerMessageId()).isNull();
		assertThat(response.errorMessage()).isEqualTo("Recipient unavailable");
	}

	@Test
	void rejectsBlankRecipientsAndContentAtTheContractBoundary() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new OutboundMessage(" ", "message"))
				.withMessage("recipient must not be blank");
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new OutboundMessage("maria@example.com", " "))
				.withMessage("content must not be blank");
	}

	@Test
	void rejectsInconsistentProviderResponses() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new ProviderResponse(
						ChannelType.EMAIL,
						ProviderStatus.ACCEPTED,
						null,
						null));
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new ProviderResponse(
						ChannelType.EMAIL,
						ProviderStatus.REJECTED,
						"external-id",
						"rejected"));
	}
}
