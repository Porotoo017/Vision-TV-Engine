package com.vision.tv.repository

import com.vision.tv.data.Channel
import com.vision.tv.data.ChannelDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChannelRepository @Inject constructor(
    private val channelDao: ChannelDao
) {
    val allChannels: Flow<List<Channel>> = channelDao.getAllChannels()

    suspend fun refreshChannels(channels: List<Channel>) {
        channelDao.insertAll(channels)
    }
}
