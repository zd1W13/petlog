package com.example.app.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.app.domain.Pet;
import com.example.app.service.CareService;
import com.example.app.service.PetService;

@Controller
public class PetController {

	// ペットに関する処理を行うService
	private final PetService petService;
	private final CareService careService;

	// 画像を保存するフォルダ
	private static final String UPLOAD_DIR = "uploads/pets/";

	// PetServiceを受け取って使えるようにする
	public PetController(
			PetService petService,
			CareService careService) {

		this.petService = petService;
		this.careService = careService;
	}

	// ペット詳細画面を表示する
	@GetMapping("/pets/{id}")
	public String showDetail(
			@PathVariable Integer id,
			Model model) {

		// IDを使って対象のペット情報を1件取得する
		Pet pet = petService.getPetById(id);

		// 生年月日から現在の年齢を計算する
		int age = Period.between(
				pet.getBirthDate(),
				LocalDate.now()).getYears();

		// 予防接種の今後の予定をすべて取得する
		var nextVaccines = careService.getUpcomingSchedules(id, "予防接種");
		
		// お薬投与の今後の予定をすべて取得する
		var nextMedicines =
		        careService.getUpcomingSchedules(id, "お薬投与");
		
		// 通院の今後の予定をすべて取得する
		var nextHospitals =
		        careService.getUpcomingSchedules(id, "通院");

		// ペット情報を画面へ渡す
		model.addAttribute("pet", pet);

		// 計算した年齢を画面へ渡す
		model.addAttribute("age", age);

		// 予防接種の今後の予定を画面へ渡す
		model.addAttribute("nextVaccines", nextVaccines);

		// お薬投与の今後の予定を画面へ渡す
		model.addAttribute("nextMedicines", nextMedicines);

		// 通院の今後の予定を画面へ渡す
		model.addAttribute("nextHospitals", nextHospitals);

		return "pet/petDetail";
	}

	// ペット登録画面を表示する
	@GetMapping("/pets/add")
	public String showAddForm(Model model) {

		// 登録フォームで使用する空のPetオブジェクトを渡す
		model.addAttribute("pet", new Pet());

		return "pet/petAdd";
	}

	// ペット登録処理
	@PostMapping("/pets/add")
	public String add(
			@Valid Pet pet,
			BindingResult result) {

		// バリデーションエラーがある場合は登録画面へ戻る
		if (result.hasErrors()) {
			return "pet/petAdd";
		}

		// 入力されたペット情報をDBへ登録する
		petService.addPet(pet);

		// 登録後はTOP画面へ戻る
		return "redirect:/";
	}

	// ペット編集画面を表示する
	@GetMapping("/pets/edit/{id}")
	public String showEditForm(
			@PathVariable Integer id,
			Model model) {

		// 編集するペット情報をDBから取得する
		Pet pet = petService.getPetById(id);

		// 現在のペット情報を編集画面へ渡す
		model.addAttribute("pet", pet);

		return "pet/petEdit";
	}

	// ペット情報を更新する
	@PostMapping("/pets/edit/{id}")
	public String edit(
			@PathVariable Integer id,
			@Valid Pet pet,
			BindingResult result,
			@RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

		// URLから受け取ったIDをPetオブジェクトに設定する
		pet.setId(id);

		// 現在DBに登録されているペット情報を取得する
		Pet currentPet = petService.getPetById(id);

		// 現在登録されている画像パスを引き継ぐ
		pet.setImagePath(currentPet.getImagePath());

		// バリデーションエラーがある場合は編集画面へ戻る
		if (result.hasErrors()) {
			return "pet/petEdit";
		}

		// 新しい画像が選択されている場合
		if (imageFile != null && !imageFile.isEmpty()) {

			try {
				// 元のファイル名を取得する
				String originalFilename = imageFile.getOriginalFilename();

				// 拡張子を取得する
				String extension = "";

				if (originalFilename != null
						&& originalFilename.contains(".")) {

					extension = originalFilename.substring(
							originalFilename.lastIndexOf("."));
				}

				// ファイル名が重複しないようにUUIDを使用する
				String fileName = UUID.randomUUID().toString() + extension;

				// 保存先フォルダを指定する
				Path uploadPath = Paths.get(UPLOAD_DIR);

				// uploads/petsフォルダが存在しない場合は作成する
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
				}

				// 実際の保存先を作成する
				Path filePath = uploadPath.resolve(fileName);

				// 選択された画像を保存する
				Files.copy(
						imageFile.getInputStream(),
						filePath,
						StandardCopyOption.REPLACE_EXISTING);

				// DBに保存する画像パスをPetに設定する
				pet.setImagePath(
						"/uploads/pets/" + fileName);

			} catch (IOException e) {

				// 画像保存に失敗した場合
				e.printStackTrace();

				// 編集画面にエラーメッセージを渡す
				result.reject(
						"image.upload.error",
						"画像の保存に失敗しました。");

				return "pet/petEdit";
			}
		}

		// 入力された内容でDBを更新する
		petService.updatePet(pet);

		// 更新後はTOP画面へ戻る
		return "redirect:/";
	}

	// ペット情報を削除する
	@PostMapping("/pets/delete/{id}")
	public String delete(@PathVariable Integer id) {

		// 指定されたIDのペット情報を削除する
		petService.deletePet(id);

		// 削除後は「削除完了」の情報を付けてTOP画面へ戻る
		return "redirect:/?deleted=true";
	}

	// 医療・ケア情報画面を表示する
	@GetMapping("/pets/{id}/care")
	public String showCare(
			@PathVariable Integer id,
			Model model) {

		// 対象のペット情報を取得する
		Pet pet = petService.getPetById(id);

		// 対象のペットの医療・ケア情報を取得する
		var careList = careService.getCareListByPetId(id);

		// ペット情報を画面へ渡す
		model.addAttribute("pet", pet);

		// 医療・ケア情報一覧を画面へ渡す
		model.addAttribute("careList", careList);

		// 医療・ケア情報画面を表示する
		return "care/petCare";
	}
}