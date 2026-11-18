package com.example.ott.dto.response;

import com.example.ott.entity.Channel;

public record ChannelResponse(
        Long id,
        String name,
        String category,
        String streamUrl,
        String logoUrl,
        Boolean isActive
) {
    public static ChannelResponse from(Channel channel) {
        if (channel == null) {
            return null;
        }
        return new ChannelResponse(
                channel.getId(),
                channel.getName(),
                channel.getCategory(),
                channel.getStreamUrl(),
                channel.getLogoUrl(),
                channel.getIsActive()
        );
    }
}
