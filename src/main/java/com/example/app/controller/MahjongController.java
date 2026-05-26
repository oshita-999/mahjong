package com.example.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.app.domain.GameTile;
import com.example.app.mapper.GameMapper;
import com.example.app.service.MahjongService;

@Controller
public class MahjongController {
	@Autowired
	private MahjongService mahjongService;
	@Autowired
	private GameMapper gameMapper;

	@PostMapping("/game/discard")
	public String discard(@RequestParam("tileId") int tileId, @RequestParam("player") String player) {
		int gameId = 1;
		// プレイヤー情報を含めてサービスを呼び出す
		mahjongService.discardAndNextTurn(gameId, tileId, player);
		return "redirect:/game";
	}

	@PostMapping("/game/setup")
	public String setup() {
		int gameId = 1;
		// 以前作成した、136枚を生成してDBに保存するメソッドを呼び出す
		mahjongService.startGame(gameId);
		return "redirect:/game";
	}

	@GetMapping("/game")
	public String showGame(Model model) {
		int gameId = 1;
		String turn = gameMapper.selectCurrentTurn(gameId);

		model.addAttribute("turn", turn);

		// --- 【修正・追加箇所】 ---
		// 13枚の通常手牌を取得（今まで通りソートされて取得されます）
		model.addAttribute("handP1", gameMapper.selectPlayerHand(gameId, "HAND_P1"));
		model.addAttribute("handP2", gameMapper.selectPlayerHand(gameId, "HAND_P2"));

		// ツモ牌を別途取得してModelに追加（selectPlayerHandメソッドをそのまま流用できます）
		List<GameTile> tsumoP1List = gameMapper.selectPlayerHand(gameId, "TSUMO_P1");
		List<GameTile> tsumoP2List = gameMapper.selectPlayerHand(gameId, "TSUMO_P2");

		// リストのままだと扱いづらいので、1枚だけ取り出して渡す（いなければnull）
		model.addAttribute("tsumoP1", tsumoP1List.isEmpty() ? null : tsumoP1List.get(0));
		model.addAttribute("tsumoP2", tsumoP2List.isEmpty() ? null : tsumoP2List.get(0));
		// -------------------------

		model.addAttribute("discardsP1", gameMapper.selectDiscardsByPlayer(gameId, "P1"));
		model.addAttribute("discardsP2", gameMapper.selectDiscardsByPlayer(gameId, "P2"));

		return "game_screen";
	}
}
