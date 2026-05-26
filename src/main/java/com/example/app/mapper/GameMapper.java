package com.example.app.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.app.domain.GameTile;

@Mapper
public interface GameMapper {
	//山を一括登録
	void insertWall(List<GameTile> tiles);

	// 指定したプレイヤーの手牌を取得
	List<GameTile> selectPlayerHand(@Param("gameId") int gameId, @Param("status") String status);

	//牌のステータスを更新（打牌やツモに使用）
	@Update("UPDATE game_tiles SET status = #{status}, discard_order = #{discardOrder} WHERE id = #{id}")
	void updateTileStatus(@Param("id") int id, @Param("status") String status,
			@Param("discardOrder") Integer discardOrder);

	// 山の次の一枚を取得
	GameTile selectNextTile(@Param("gameId") int gameId);

	// 捨て牌（河）を取得
	List<GameTile> selectDiscards(@Param("gameId") int gameId);

	@Delete("DELETE FROM game_tiles WHERE game_id = #{gameId}")
	void deleteByGameId(int gameId);

	//現在のターン(P1 or P2)を取得
	@Select("SELECT current_turn FROM game_status WHERE game_id = #{gameId}")
	String selectCurrentTurn(int gameId);

	// ターンを更新
	@Update("UPDATE game_status SET current_turn = #{nextP} WHERE game_id = #{gameId}")
	void updateCurrentTurn(@Param("gameId") int gameId, @Param("nextP") String nextP);

	// 最大の捨て牌順を取得（次に捨てる牌の番号を決めるため）
	@Select("SELECT IFNULL(MAX(discard_order), 0) FROM game_tiles WHERE game_id = #{gameId}")
	int selectMaxDiscardOrder(int gameId);

	// ゲーム状態の初期登録（セットアップ用）
	@Insert("INSERT INTO game_status (game_id, current_turn) VALUES (#{gameId}, 'P1') " +
			"ON DUPLICATE KEY UPDATE current_turn = 'P1'")
	void insertInitialStatus(int gameId);

	//特定のプレイヤーの捨て牌だけを取得する
	@Select("SELECT * FROM game_tiles WHERE game_id = #{gameId} AND status = 'DISCARD' " +
			"AND discard_player = #{player} ORDER BY discard_order ASC")
	List<GameTile> selectDiscardsByPlayer(@Param("gameId") int gameId, @Param("player") String player);

	//捨て牌時に「誰が捨てたか」も含めて更新する
	@Update("UPDATE game_tiles SET status = #{status}, discard_order = #{discardOrder}, discard_player = #{player} WHERE id = #{id}")
	void updateTileWithPlayer(@Param("id") int id,
			@Param("status") String status,
			@Param("discardOrder") Integer discardOrder,
			@Param("player") String player);

}
