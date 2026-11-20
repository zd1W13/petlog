package com.example.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.app.domain.Care;
import com.example.app.domain.Pet;
import com.example.app.service.CareService;
import com.example.app.service.PetService;

@Controller
public class CareController {

	private final PetService petService;
	private final CareService careService;

	public CareController(
			PetService petService,
			CareService careService) {

		this.petService = petService;
		this.careService = careService;
	}

	// 医療・ケア情報の新規登録画面を表示する
	@GetMapping("/pets/{petId}/care/add")
	public String showAddForm(
			@PathVariable Integer petId,
			Model model) {

		// 対象のペット情報を取得する
		Pet pet = petService.getPetById(petId);

		Care care = new Care();

		care.setPetId(petId);

		// 最初は「予防接種」を選択しておく
		care.setCareType("予防接種");

		// 画面へ渡す
		model.addAttribute("pet", pet);
		model.addAttribute("care", care);

		return "care/careAdd";
	}

	// 医療・ケア情報を登録する
	@PostMapping("/pets/{petId}/care/add")
	public String addCare(
			@PathVariable Integer petId,
			Care care,
			Model model) {

		// URLのペットIDを設定する
		care.setPetId(petId);

		// 実施日と次回予定日の両方が空欄の場合
		if (care.getCareDate() == null
				&& care.getNextDate() == null) {

			// 対象のペット情報を取得する
			Pet pet = petService.getPetById(petId);

			model.addAttribute("pet", pet);
			model.addAttribute("care", care);
			model.addAttribute(
					"dateError",
					"実施日または次回予定日のどちらかを入力してください。");

			return "care/careAdd";
		}

		// DBへ登録する
		careService.addCare(care);

		// 登録後は医療・ケア一覧へ戻る
		return "redirect:/pets/" + petId + "/care";
	}

	// 医療・ケア情報を削除する
	@PostMapping("/pets/{petId}/care/delete/{careId}")
	public String deleteCare(
			@PathVariable Integer petId,
			@PathVariable Integer careId) {

		// 指定された医療・ケア情報を削除する
		careService.deleteCare(careId);

		// 削除後は医療・ケア一覧へ戻る
		return "redirect:/pets/" + petId + "/care";
	}

	// 医療・ケア情報の編集画面を表示する
	@GetMapping("/pets/{petId}/care/edit/{careId}")
	public String showEditForm(
			@PathVariable Integer petId,
			@PathVariable Integer careId,
			Model model) {

		Pet pet = petService.getPetById(petId);

		Care care = careService.getCareById(careId);
		
		 // ★確認用
	    System.out.println("careDate = " + care.getCareDate());
	    System.out.println("nextDate = " + care.getNextDate());

		model.addAttribute("pet", pet);
		model.addAttribute("care", care);

		return "care/careEdit";
	}

	// 医療・ケア情報を更新する
	@PostMapping("/pets/{petId}/care/edit/{careId}")
	public String editCare(
	        @PathVariable Integer petId,
	        @PathVariable Integer careId,
	        Care care,
	        Model model) {

	    // URLのIDを設定する
	    care.setId(careId);
	    care.setPetId(petId);

	    // 実施日と次回予定日が両方空欄の場合
	    if (care.getCareDate() == null
	            && care.getNextDate() == null) {

	        Pet pet = petService.getPetById(petId);

	        model.addAttribute("pet", pet);
	        model.addAttribute("care", care);
	        model.addAttribute(
	                "dateError",
	                "実施日または次回予定日のどちらかを入力してください。");

	        return "care/careEdit";
	    }

	    // DBを更新する
	    careService.updateCare(care);

	    // 一覧へ戻る
	    return "redirect:/pets/" + petId + "/care";
	}
}