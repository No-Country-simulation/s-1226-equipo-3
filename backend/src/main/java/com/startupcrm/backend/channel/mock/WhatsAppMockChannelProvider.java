package com.startupcrm.backend.channel.mock;

import org.springframework.stereotype.Component;

import com.startupcrm.backend.channel.ChannelType;

@Component
public final class WhatsAppMockChannelProvider extends AbstractMockChannelProvider {

	@Override
	public ChannelType channel() {
		return ChannelType.WHATSAPP;
	}
}
