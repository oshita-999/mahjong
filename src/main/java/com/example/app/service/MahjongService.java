package com.example.app.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.app.domain.GameTile;
import com.example.app.mapper.GameMapper;

@Service
public class MahjongService {

	@Autowired
	private GameMapper gameMapper;

	// 捨て牌の連番を取得するヘルパーメソッド
	private int getNextDiscardOrder(int gameId) {
		return gameMapper.selectMaxDiscardOrder(gameId) + 1;
	}

	@Transactional
	public void startGame(int gameId) {
		gameMapper.deleteByGameId(gameId);
		gameMapper.insertInitialStatus(gameId);

		List<GameTile> wall = new ArrayList<>();
		String[] types = { "MAN", "PIN", "SOU" };

		// --- 修正箇所：牌の生成ループ ---
		for (int i = 0; i < 4; i++) {
			// 数牌（マンズ・ピンズ・ソーズ）を生成
			for (String type : types) {
				for (int val = 1; val <= 9; val++) {
					// ここで作成した牌を確実にリストに追加しているか確認
					wall.add(createTile(gameId, type, val));
				}
			}
			// 字牌を生成
			for (int val = 1; val <= 7; val++) {
				wall.add(createTile(gameId, "JI", val));
			}
		}

		// デバッグ用：ここでリストのサイズが 136 になっているか確認できます
		// System.out.println("生成された牌の数: " + wall.size());

		// リストが空でないかチェック（安全策）
		if (wall.isEmpty()) {
			throw new RuntimeException("牌の生成に失敗しました。リストが空です。");
		}

		Collections.shuffle(wall);

		// 配牌処理（ここが 59行目付近だと思われます）
		for (int i = 0; i < 13; i++) {
			wall.get(i).setStatus("HAND_P1");
			wall.get(i + 13).setStatus("HAND_P2");
		}

		// 最初のツモ
		// wall.get(26).setStatus("HAND_P1");
		wall.get(26).setStatus("TSUMO_P1"); // 最初のツモは「ツモ牌」として扱う

		for (int k = 0; k < wall.size(); k++) {
			wall.get(k).setSortOrder(k);
		}
		gameMapper.insertWall(wall);
	}

	@Transactional
	public void discardAndNextTurn(int gameId, int tileId, String currentP) {
		// 1. 警告が出ていた箇所：Mapperの新しいメソッドを呼ぶ
		gameMapper.updateTileWithPlayer(tileId, "DISCARD", getNextDiscardOrder(gameId), currentP);

		// 2. ターン交代
		String nextP = currentP.equals("P1") ? "P2" : "P1";
		gameMapper.updateCurrentTurn(gameId, nextP);

		// 3. 次の人がツモる
		GameTile nextTile = gameMapper.selectNextTile(gameId);

		//if (nextTile != null) {
		// ここは既存のupdateTileStatus（引数3つ）でOK
		// gameMapper.updateTileStatus(nextTile.getId(), "HAND_" + nextP, null);
		// }
		if (nextTile != null) {
			gameMapper.updateTileStatus(nextTile.getId(), "TSUMO_" + nextP, null); // TSUMO_P1 または TSUMO_P2 にする
		}
	}

	// 警告が出ていた箇所：このメソッドがクラス内の「}」の内側に正しく定義されているか確認
	private GameTile createTile(int gameId, String type, int val) {
		GameTile t = new GameTile();
		t.setGameId(gameId);
		t.setTileType(type);
		t.setTileValue(val);
		t.setStatus("WALL");
		return t;
	}
}
