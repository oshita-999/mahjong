package com.example.app.domain;

import lombok.Data;

@Data
public class GameTile {
	private Integer gameId;
	private String status;
	private Integer sortOrder;

	private Integer id;
	private String tileType; // w, p, s, z
	private Integer tileValue; // 1-9, 字牌は1-7

	// 画面表示用の文字列を生成するメソッド
	public String getDisplayName() {
		// DBの中身が "JI" の場合
		if ("JI".equals(tileType)) {
			return switch (tileValue) {
			case 1 -> "東";
			case 2 -> "南";
			case 3 -> "西";
			case 4 -> "北";
			case 5 -> "白";
			case 6 -> "發";
			case 7 -> "中";
			default -> tileValue + "字";
			};
		}
		// 数牌の場合（MAN, PIN, SOU）
		String suffix = switch (tileType) {
		case "MAN" -> "w";
		case "PIN" -> "p";
		case "SOU" -> "s";
		default -> tileType;
		};
		return tileValue + suffix;
	}
}
