package com.hh.heritageapp.ui.screen.board

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.respone.UserResponse
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class BoardViewModel @Inject constructor(
    private val repository: HeriRepository,
    @param:ApplicationContext private val context: Context,
) : BaseViewModelHerit() {

    private val _boardItems = MutableStateFlow<List<BoardListItem>>(emptyList())
    val boardItems: StateFlow<List<BoardListItem>> = _boardItems.asStateFlow()

    init {
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            val currentUserId = runCatching {
                justSubscribe(
                    source = repository.getPlayer(),
                    progressType = ProgressType.NoProgress,
                ).first().id
            }.getOrNull()

            justSubscribe(
                source = repository.getLeaderboard(),
                progressType = ProgressType.ProgressDialog,
            ).collect { users ->
                _boardItems.value = mapUsersToBoardItems(users, currentUserId)
            }
        }
    }

    private fun mapUsersToBoardItems(
        users: List<UserResponse>,
        currentUserId: Int?,
    ): List<BoardListItem> {
        if (users.isEmpty()) return emptyList()
        return buildList {
            if (users.size >= 3) {
                add(
                    BoardListItem.Podium(
                        rank1 = users[0].toPodiumPlayer(1),
                        rank2 = users[1].toPodiumPlayer(2),
                        rank3 = users[2].toPodiumPlayer(3),
                    ),
                )
                users.drop(3).forEachIndexed { index, user ->
                    val rank = index + 4
                    add(user.toPlayerRow(rank, currentUserId))
                }
            } else {
                users.forEachIndexed { index, user ->
                    add(user.toPlayerRow(index + 1, currentUserId))
                }
            }
        }
    }

    private fun UserResponse.toPodiumPlayer(rank: Int) = PodiumPlayer(
        rank = rank,
        username = displayName(),
        points = scorePoints(),
    )

    private fun UserResponse.toPlayerRow(rank: Int, currentUserId: Int?) = BoardListItem.PlayerRow(
        rank = rank,
        username = displayName(),
        userId = id?.toString().orEmpty(),
        level = level ?: 0,
        points = scorePoints(),
        isCurrentUser = id != null && id == currentUserId,
        resId = avatarDrawableRes(rank),
    )

    private fun UserResponse.displayName(): String =
        name?.takeIf { it.isNotBlank() } ?: email?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.spot_detail_value_empty)

    private fun UserResponse.scorePoints(): Int =
        max(0, rankProgress ?: rank ?: 0)

    private fun avatarDrawableRes(rank: Int): Int {
        val index = (rank - 1).mod(AVATAR_RES_IDS.size)
        return AVATAR_RES_IDS[index]
    }

    companion object {
        private val AVATAR_RES_IDS = intArrayOf(
            R.drawable.ava_4,
            R.drawable.ava_5,
            R.drawable.ava_6,
            R.drawable.ava_7,
            R.drawable.ava_8,
            R.drawable.ava_9,
            R.drawable.ava_10,
            R.drawable.ava_11,
            R.drawable.ava_12,
        )
    }
}
