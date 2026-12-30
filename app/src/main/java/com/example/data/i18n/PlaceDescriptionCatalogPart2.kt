package com.example.data.i18n

private val shortDescriptionTranslations: Map<String, TranslatedDescriptionBundle> =
  mapOf(
    normalizeDescriptionKey("Convenience store") to
      TranslatedDescriptionBundle(
        th = "ร้านสะดวกซื้อ",
        de = "Lebensmittel- und Gemischtwarenladen",
        fr = "Supérette / Magasin de proximité",
        ru = "Минимаркет / Магазин товаров первой необходимости",
        zh = "便利店",
      ),
    normalizeDescriptionKey("Convenience store/Gas Station") to
      TranslatedDescriptionBundle(
        th = "ร้านสะดวกซื้อและสถานีบริการน้ำมัน",
        de = "Mini-Markt & Tankstelle",
        fr = "Supérette et station-service",
        ru = "Минимаркет и автозаправка",
        zh = "便利店及加油站",
      ),
    normalizeDescriptionKey("Fresh food (อาหารสด)") to
      TranslatedDescriptionBundle(
        th = "ตลาดอาหารสด วัตถุดิบท้องถิ่น",
        de = "Frische Lebensmittel & Lokalmarkt",
        fr = "Produits frais et marché local",
        ru = "Свежие продукты и местный рынок",
        zh = "生鲜食品与当地市场",
      ),
    normalizeDescriptionKey("Gas Station") to
      TranslatedDescriptionBundle(
        th = "สถานีบริการน้ำมัน",
        de = "Tankstelle",
        fr = "Station-service",
        ru = "Автозаправочная станция",
        zh = "加油站",
      ),
    normalizeDescriptionKey("Healing Institute") to
      TranslatedDescriptionBundle(
        th = "ศูนย์ดูแลสุขภาพและบำบัดธรรมชาติ",
        de = "Ganzheitliches Heil- und Gesundheitszentrum",
        fr = "Centre de bien-être et de soins naturels",
        ru = "Оздоровительный и лечебный центр",
        zh = "自然疗愈与养生中心",
      ),
    normalizeDescriptionKey("Liquor") to
      TranslatedDescriptionBundle(
        th = "ร้านจำหน่ายเครื่องดื่ม",
        de = "Getränke- und Spirituosengeschäft",
        fr = "Vente de boissons et spiritueux",
        ru = "Магазин напитков",
        zh = "酒水饮品店",
      ),
    normalizeDescriptionKey("Liquor/Convenience store") to
      TranslatedDescriptionBundle(
        th = "ร้านสะดวกซื้อและจำหน่ายเครื่องดื่ม",
        de = "Mini-Markt & Getränkeladen",
        fr = "Supérette et boissons",
        ru = "Минимаркет и напитки",
        zh = "酒水及日用便利店",
      ),
    normalizeDescriptionKey("Liquor/Convenience store/Gas Station") to
      TranslatedDescriptionBundle(
        th = "ร้านสะดวกซื้อ เครื่องดื่ม และบริการเติมน้ำมัน",
        de = "Mini-Markt, Getränke & Tankservice",
        fr = "Supérette, boissons et carburant",
        ru = "Минимаркет, напитки и топливо",
        zh = "酒水便利店及加油服务",
      ),
    normalizeDescriptionKey("Medicines (ยารักษาโรค)") to
      TranslatedDescriptionBundle(
        th = "ร้านขายยาและเวชภัณฑ์",
        de = "Apotheke & Medikamente",
        fr = "Pharmacie et médicaments",
        ru = "Аптека и медикаменты",
        zh = "药房与日常药品",
      ),
    normalizeDescriptionKey("Moterbike rentals") to
      TranslatedDescriptionBundle(
        th = "บริการให้เช่ารถจักรยานยนต์",
        de = "Roller- und Motorradverleih",
        fr = "Location de scooters et motos",
        ru = "Аренда мотобайков и скутеров",
        zh = "摩托车租赁服务",
      ),
    normalizeDescriptionKey("Muay Thai Boxing Gym") to
      TranslatedDescriptionBundle(
        th = "ค่ายมวยไทยและฟิตเนส",
        de = "Muay-Thai-Trainingsstudio",
        fr = "Salle de boxe Muay Thaï",
        ru = "Зал тайского бокса Муай-тай",
        zh = "泰拳训练馆",
      ),
    normalizeDescriptionKey("Religious site (ศาสนสถาน)") to
      TranslatedDescriptionBundle(
        th = "ศาสนสถานในชุมชนท้องถิ่น",
        de = "Religiöse Stätte / Moschee",
        fr = "Lieu de culte local",
        ru = "Религиозное место (мечеть)",
        zh = "当地宗教场所（清真寺）",
      ),
    normalizeDescriptionKey("Thai Cooking Class") to
      TranslatedDescriptionBundle(
        th = "คลาสเรียนทำอาหารไทย",
        de = "Thailändischer Kochkurs",
        fr = "Cours de cuisine thaïlandaise",
        ru = "Кулинарный мастер-класс тайской кухни",
        zh = "泰式烹饪课程",
      ),
    normalizeDescriptionKey("Yoga Class") to
      TranslatedDescriptionBundle(
        th = "คลาสฝึกโยคะและรีทรีต",
        de = "Yoga-Kurse & Retreat",
        fr = "Cours et retraite de yoga",
        ru = "Занятия йогой и ретрит",
        zh = "瑜伽课程与静修",
      ),
  )

private val callRegex = Regex("""^Call\s+(.+)$""", RegexOption.IGNORE_CASE)
private val emergencyCallRegex = Regex("""^Emergency\s+Call\s+(.+)$""", RegexOption.IGNORE_CASE)
private val rescueCallRegex =
  Regex("""^Volunteer\s+Rescue\s+and\s+Emergency\s+Call\s+No\.?\s*(.+)$""", RegexOption.IGNORE_CASE)

object PlaceDescriptionCatalog {
  fun translate(rawDescription: String, language: AppLanguage): String {
    if (language == AppLanguage.EN || rawDescription.isBlank()) return rawDescription
    val normalized = normalizeDescriptionKey(rawDescription)

    richDescriptionTranslations[normalized]?.let { return it.forLanguage(language) }
    shortDescriptionTranslations[normalized]?.let { return it.forLanguage(language) }

    rescueCallRegex.matchEntire(normalized)?.let { match ->
      val number = match.groupValues[1].trim()
      return when (language) {
        AppLanguage.TH -> "หน่วยกู้ภัยอาสาสมัครและสายด่วนฉุกเฉิน โทร $number"
        AppLanguage.DE -> "Freiwilliger Rettungsdienst & Notruf: $number"
        AppLanguage.FR -> "Secours bénévoles et numéro d'urgence : $number"
        AppLanguage.RU -> "Волонтёрская спасательная служба, экстренный вызов: $number"
        AppLanguage.ZH -> "志愿救援与紧急求助电话：$number"
        AppLanguage.EN -> rawDescription
      }
    }

    emergencyCallRegex.matchEntire(normalized)?.let { match ->
      val number = match.groupValues[1].trim()
      return when (language) {
        AppLanguage.TH -> "สายด่วนฉุกเฉิน โทร $number"
        AppLanguage.DE -> "Notruf: $number"
        AppLanguage.FR -> "Appel d'urgence : $number"
        AppLanguage.RU -> "Экстренный вызов: $number"
        AppLanguage.ZH -> "紧急联系电话：$number"
        AppLanguage.EN -> rawDescription
      }
    }

    callRegex.matchEntire(normalized)?.let { match ->
      val number = match.groupValues[1].trim()
      return when (language) {
        AppLanguage.TH -> "โทรศัพท์ $number"
        AppLanguage.DE -> "Telefon: $number"
        AppLanguage.FR -> "Téléphone : $number"
        AppLanguage.RU -> "Телефон: $number"
        AppLanguage.ZH -> "联系电话：$number"
        AppLanguage.EN -> rawDescription
      }
    }

    return rawDescription
  }
}
