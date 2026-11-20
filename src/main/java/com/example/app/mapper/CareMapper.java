
package com.example.app.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.app.domain.Care;

@Mapper
public interface CareMapper {

	// 指定したペットの医療・ケア記録をすべて取得
	List<Care> selectByPetId(Integer petId);

	// 指定したIDの医療・ケア記録を1件取得
	Care selectById(Integer id);

	// 医療・ケア記録を新規登録
	void insert(Care care);

	// 医療・ケア記録を更新
	void update(Care care);

	// 医療・ケア記録を削除
	void delete(Integer id);

	// 指定したペット・種類の次回予定を取得
	Care selectNextSchedule(
			@Param("petId") Integer petId,
			@Param("careType") String careType);

	// 指定したペット・種類の今後の予定をすべて取得する
	List<Care> selectUpcomingSchedules(
			@Param("petId") Integer petId,
			@Param("careType") String careType);
}
