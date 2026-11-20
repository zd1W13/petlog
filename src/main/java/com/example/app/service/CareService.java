package com.example.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.app.domain.Care;
import com.example.app.mapper.CareMapper;

@Service
public class CareService {

	// CareMapperを使えるようにする
	private final CareMapper careMapper;

	// コンストラクタでCareMapperを受け取る
	public CareService(CareMapper careMapper) {
		this.careMapper = careMapper;
	}

	// 指定したペットの医療・ケア情報一覧を取得する
	public List<Care> getCareListByPetId(Integer petId) {
		return careMapper.selectByPetId(petId);
	}

	// 指定したIDの医療・ケア情報を取得する
	public Care getCareById(Integer id) {
		return careMapper.selectById(id);
	}

	// 医療・ケア情報を登録する
	public void addCare(Care care) {
		careMapper.insert(care);
	}

	// 医療・ケア情報を更新する
	public void updateCare(Care care) {
		careMapper.update(care);
	}

	// 医療・ケア情報を削除する
	public void deleteCare(Integer id) {
		careMapper.delete(id);
	}

	// 指定したペット・種類の次回予定を取得する
	public Care getNextSchedule(Integer petId, String careType) {
		return careMapper.selectNextSchedule(petId, careType);
	}

	// 指定したペット・種類の今後の予定をすべて取得する
	public List<Care> getUpcomingSchedules(
			Integer petId,
			String careType) {

		return careMapper.selectUpcomingSchedules(
				petId,
				careType);
	}
}