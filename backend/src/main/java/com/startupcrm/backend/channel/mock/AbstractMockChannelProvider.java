package com.startupcrm.backend.channel.mock;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import com.startupcrm.backend.channel.ChannelProvider;
import com.startupcrm.backend.channel.ChannelType;
import com.startupcrm.backend.channel.OutboundMessage;
import com.startupcrm.backend.channel.ProviderResponse;

abstract class AbstractMockChannelProvider implements ChannelProvider {

	@Override
	public final ProviderResponse send(OutboundMessage message) {
		Objects.requireNonNull(message, "message must not be null");
		String providerMessageId = "mock-" + channel().name().toLowerCase(Locale.ROOT) + "-" + UUID.randomUUID();
		return ProviderResponse.accepted(channel(), providerMessageId);
	}

	@Override
	public abstract ChannelType channel();
}
