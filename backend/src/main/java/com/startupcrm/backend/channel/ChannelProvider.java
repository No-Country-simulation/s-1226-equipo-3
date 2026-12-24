package com.startupcrm.backend.channel;

public interface ChannelProvider {

	ChannelType channel();

	ProviderResponse send(OutboundMessage message);
}
