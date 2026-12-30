package com.example.data.i18n

data class TranslatedDescriptionBundle(
  val th: String,
  val de: String,
  val fr: String,
  val ru: String,
  val zh: String,
) {
  fun forLanguage(language: AppLanguage): String =
    when (language) {
      AppLanguage.EN -> ""
      AppLanguage.TH -> th
      AppLanguage.DE -> de
      AppLanguage.FR -> fr
      AppLanguage.RU -> ru
      AppLanguage.ZH -> zh
    }
}

internal fun normalizeDescriptionKey(raw: String): String =
  raw
    .trim()
    .replace("\r\n", "\n")
    .replace('“', '"')
    .replace('”', '"')
    .replace('’', '\'')
    .replace(Regex("[ \\t]*\\n[ \\t]*"), "\n")
    .replace(Regex(" {2,}"), " ")

internal val richDescriptionTranslations: Map<String, TranslatedDescriptionBundle> =
  mapOf(
    normalizeDescriptionKey(
      """
      "Manoh Pier – The Gateway to Koh Yao Noi"
      Escape the hustle and bustle and head to 'Tha Manoh'—the gateway to Koh Yao Noi from Phuket. This serene spot welcomes you with crystal-clear waters, lush mangrove forests, and the simple, authentic lifestyle of local fishermen. Experience the pure joy of nature and get ready to embark on a new journey today.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ท่าเรือมาเนาะห์ – ประตูสู่เกาะยาวน้อย"
          หลีกหนีความวุ่นวายแล้วมุ่งหน้าสู่ 'ท่ามาเนาะห์' ประตูเชื่อมต่อเกาะยาวน้อยจากฝั่งภูเก็ต จุดเริ่มต้นอันเงียบสงบที่ต้อนรับคุณด้วยน้ำทะเลใสสะอาด ป่าโกงกางอันอุดมสมบูรณ์ และวิถีชีวิตชาวประมงพื้นบ้านที่เรียบง่ายแต่มีเสน่ห์ มาสัมผัสความบริสุทธิ์ของธรรมชาติและเริ่มต้นการเดินทางครั้งใหม่ได้แล้ววันนี้
          """.trimIndent(),
        de =
          """
          "Manoh Pier – Das Tor nach Koh Yao Noi"
          Entfliehen Sie dem Trubel und erreichen Sie 'Tha Manoh' – das Tor von Phuket nach Koh Yao Noi. Dieser ruhige Anleger empfängt Sie mit kristallklarem Wasser, üppigen Mangrovenwäldern und dem schlichten, authentischen Alltag der einheimischen Fischer. Erleben Sie unberührte Natur und starten Sie noch heute in ein neues Inselabenteuer.
          """.trimIndent(),
        fr =
          """
          "Jetée de Manoh – La porte d'entrée de Koh Yao Noi"
          Échappez à l'agitation et rejoignez 'Tha Manoh', la porte d'entrée de Koh Yao Noi depuis Phuket. Ce lieu paisible vous accueille avec des eaux cristallines, des mangroves luxuriantes et le mode de vie simple et authentique des pêcheurs locaux. Savourez la beauté pure de la nature et préparez-vous pour une nouvelle aventure.
          """.trimIndent(),
        ru =
          """
          "Пирс Мано – Ворота на Ко Яо Ной"
          Оставьте суету позади и отправляйтесь на пирс «Тха Мано» — главные морские ворота на Ко Яо Ной со стороны Пхукета. Это умиротворённое место встречает гостей кристально чистой водой, густыми мангровыми лесами и неспешной жизнью местных рыбаков. Почувствуйте гармонию природы и начните своё путешествие уже сегодня.
          """.trimIndent(),
        zh =
          """
          “马诺码头——通往大长岛的大门”
          远离都市喧嚣，前往从普吉岛进入大长岛的门户“Tha Manoh”。这片宁静的海湾以清澈见底的海水、茂密的红树林以及当地渔民淳朴真实的生活方式迎接您的到来。感受纯正的自然之美，今天就开始一段全新的海岛旅程吧。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Baan Tha Khao Pier: Where Time Slows Down"
      A gateway to Koh Yao Noi from Krabi, an island embraced by serene nature and the perfect starting point for a truly relaxing getaway. Witness the local fishing lifestyle and experience the breathtaking beauty of the Andaman Sea—a sight sure to captivate every heart.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ท่าเทียบเรือบ้านท่าเขา: ที่ที่เวลาหมุนช้าลง"
          ประตูสู่เกาะยาวน้อยจากฝั่งกระบี่ เกาะที่โอบล้อมด้วยธรรมชาติอันสงบงามและเป็นจุดเริ่มต้นที่สมบูรณ์แบบสำหรับการพักผ่อนอย่างแท้จริง ชมวิถีชีวิตการทำประมงพื้นบ้านพร้อมความงดงามตระการตาของทะเลอันดามันที่จะทำให้คุณหลงรักตั้งแต่แรกเห็น
          """.trimIndent(),
        de =
          """
          "Baan Tha Khao Pier: Wo die Zeit langsamer vergeht"
          Das Tor nach Koh Yao Noi von Krabi aus – umgeben von stiller Natur und der ideale Ausgangspunkt für eine wahrhaft erholsame Auszeit. Beobachten Sie das traditionelle Fischerleben und genießen Sie den atemberaubenden Blick über die Andamanensee.
          """.trimIndent(),
        fr =
          """
          "Jetée de Baan Tha Khao : là où le temps ralentit"
          Porte d'accès à Koh Yao Noi depuis Krabi, cette jetée entourée d'une nature paisible est le point de départ idéal pour une escapade reposante. Observez la vie quotidienne des pêcheurs et admirez la splendeur de la mer d'Andaman.
          """.trimIndent(),
        ru =
          """
          "Пирс Баан Тха Кхао: там, где время замедляется"
          Ворота на Ко Яо Ной со стороны Краби — идеальное начало спокойного отдыха в объятиях природы. Понаблюдайте за бытом местных рыбаков и насладитесь завораживающими видами Андаманского моря, которые покоряют с первого взгляда.
          """.trimIndent(),
        zh =
          """
          “班塔考码头：时光慢下来的地方”
          这里是来自甲米方向登上大长岛的门户，被宁静自然温柔环抱，是开启真正悠闲假期的完美起点。欣赏当地渔民的日常生活，感受安达曼海令人屏息的壮丽海景。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Laem Sai Pier: Touch the Heart of Koh Yao Noi"
      A gateway to a tranquil way of life, Laem Sai Ferry Pier welcomes you with expansive sea views and the scattering of islands across Phang Nga Bay—the perfect starting point for a genuine nature retreat on Koh Yao Noi.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ท่าเรือแหลมไทร: สัมผัสหัวใจแห่งเกาะยาวน้อย"
          ประตูสู่วิถีชีวิตอันเรียบง่ายและเงียบสงบ ท่าเรือเฟอร์รี่แหลมไทรต้อนรับคุณด้วยวิวทะเลกว้างไกลสุดสายตาและหมู่เกาะน้อยใหญ่ที่เรียงรายกลางอ่าวพังงา จุดเริ่มต้นที่ลงตัวของการพักผ่อนท่ามกลางธรรมชาติบนเกาะยาวน้อย
          """.trimIndent(),
        de =
          """
          "Laem Sai Pier: Das Herz von Koh Yao Noi spüren"
          Als Tor zu einem ruhigen Inselleben empfängt Sie der Fähranleger Laem Sai mit weitem Meerblick und den verstreuten Inseln der Bucht von Phang Nga – der perfekte Start für Ihre Auszeit in der Natur.
          """.trimIndent(),
        fr =
          """
          "Jetée de Laem Sai : au cœur de Koh Yao Noi"
          Porte ouverte sur un mode de vie serein, l'embarcadère de Laem Sai vous accueille avec une vue panoramique sur les îles parsemant la baie de Phang Nga, un point de départ idéal pour une retraite en pleine nature.
          """.trimIndent(),
        ru =
          """
          "Пирс Лэм Сай: прикоснитесь к сердцу Ко Яо Ной"
          Паромный пирс Лэм Сай открывает путь к тихой островной жизни и встречает просторными морскими пейзажами с россыпью островов залива Пханг Нга — идеальное начало отдыха на природе.
          """.trimIndent(),
        zh =
          """
          “莱姆赛码头：触碰大长岛之心”
          通往宁静海岛生活的门户，莱姆赛渡轮码头以辽阔海景和点缀在攀牙湾的座座岛屿迎接您的到来，是在大长岛开启纯正自然之旅的绝佳起点。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Unlocking the hidden side of Koh Yao Noi at Baan An Pao Pier!"
      A gateway to the serene lifestyle and pristine nature of Koh Yao Noi, welcoming you with a long pier stretching out toward emerald-clear waters and a picturesque view of the islands dotting Phang Nga Bay—the start of a getaway you will fall in love with from the very first moment you arrive.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "เปิดมุมลับของเกาะยาวน้อยที่ท่าเทียบเรือบ้านอันเป้า"
          ประตูสู่วิถีชีวิตอันสงบและธรรมชาติที่ยังคงความบริสุทธิ์ ต้อนรับคุณด้วยสะพานท่ายาวที่ทอดตัวสู่ผืนน้ำสีมรกตใสสะอาด พร้อมทิวทัศน์หมู่เกาะกลางอ่าวพังงาอันงดงามดั่งภาพวาด ประทับใจตั้งแต่วินาทีแรกที่มาถึง
          """.trimIndent(),
        de =
          """
          "Die versteckte Seite von Koh Yao Noi am Baan An Pao Pier!"
          Ein ruhiger Zugang zur unberührten Natur der Insel: Ein langer Steg führt über smaragdgrünes Wasser mit malerischem Blick auf die Inseln der Phang-Nga-Bucht – ein Urlaubsbeginn zum Verlieben ab dem ersten Moment.
          """.trimIndent(),
        fr =
          """
          "Découvrez la face cachée de Koh Yao Noi à la jetée de Baan An Pao !"
          Un long ponton s'avançant vers des eaux couleur émeraude et une vue pittoresque sur les îles de la baie de Phang Nga vous accueillent dès votre arrivée pour une parenthèse nature inoubliable.
          """.trimIndent(),
        ru =
          """
          "Откройте скрытую сторону Ко Яо Ной на пирсе Баан Ан Пао!"
          Длинный пирс уходит прямо в изумрудно-прозрачные воды с живописным видом на острова залива Пханг Нга — здесь начинается отдых, в который влюбляешься с первой минуты.
          """.trimIndent(),
        zh =
          """
          “在班安保码头解锁大长岛的秘境之美”
          这里是通往宁静生活与原始自然的窗口，绵长的栈桥伸向祖母绿般澄澈的海水，远眺攀牙湾星罗棋布的岛屿，从抵达的第一刻起便令人心动。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Unforgettable Moments at the Old Pier"
      A gateway to Koh Yao Noi, embraced by sweeping Andaman Sea vistas and lush mangrove forests—the perfect starting point for a tranquil getaway where you can experience the charming coastal lifestyle of the South.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ช่วงเวลาอันน่าจดจำที่สะพานท่าเทียบเรือเก่า"
          ประตูสู่เกาะยาวน้อยที่โอบล้อมด้วยทิวทัศน์ท้องทะเลอันดามันกว้างไกลและแนวป่าโกงกางอันเขียวขจี จุดเริ่มต้นที่เงียบสงบให้คุณได้ซึมซับเสน่ห์วิถีชีวิตชาวเลแห่งภาคใต้
          """.trimIndent(),
        de =
          """
          "Unvergessliche Momente am Alten Pier"
          Umgeben von weiten Ausblicken auf die Andamanensee und dichten Mangrovenwäldern bietet der alte Anleger einen ruhigen Einstieg in das charmante Küstenleben Südthailands.
          """.trimIndent(),
        fr =
          """
          "Instants inoubliables à l'Ancienne Jetée"
          Baignée par de vastes panoramas sur la mer d'Andaman et bordée de mangroves verdoyantes, cette ancienne jetée est idéale pour goûter au charme authentique de la vie côtière du Sud.
          """.trimIndent(),
        ru =
          """
          "Незабываемые мгновения на Старом пирсе"
          Окружённый панорамами Андаманского моря и густыми мангровыми зарослями, старый пирс станет прекрасным началом тихого отдыха среди очарования южного побережья Таиланда.
          """.trimIndent(),
        zh =
          """
          “老码头的难忘时光”
          这里被壮阔的安达曼海景与翠绿的红树林环抱，是开启宁静假日、感受泰南迷人海岸生活方式的理想起点。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Tha Ton Do Bridge: A Walk Through Nature's Paradise"
      Experience the serene beauty of a wooden bridge stretching out toward a panoramic 360-degree sea view. Tha Ton Do Bridge on Koh Yao Noi is a romantic sunrise spot—a hidden gem that nature enthusiasts and photography lovers simply cannot miss.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "สะพานท่าต้นโด: เดินเล่นท่ามกลางสวรรค์แห่งธรรมชาติ"
          สัมผัสความงดงามเงียบสงบของสะพานไม้ที่ทอดยาวออกไปสู่จุดชมวิวทะเลแบบ 360 องศา สะพานท่าต้นโดคือจุดชมพระอาทิตย์ขึ้นสุดโรแมนติกบนเกาะยาวน้อย ที่สายธรรมชาติและคนรักการถ่ายภาพไม่ควรพลาด
          """.trimIndent(),
        de =
          """
          "Tha Ton Do Brücke: Ein Spaziergang durch das Naturparadies"
          Erleben Sie die ruhige Schönheit eines Holzstegs mit 360-Grad-Meerblick. Die Brücke ist ein romantischer Ort für den Sonnenaufgang und ein Geheimtipp für Natur- und Fotobegeisterte.
          """.trimIndent(),
        fr =
          """
          "Pont de Tha Ton Do : une balade au paradis naturel"
          Parcourez ce pont en bois s'ouvrant sur un panorama marin à 360 degrés. C'est un spot romantique prisé au lever du soleil, incontournable pour les amoureux de nature et de photographie.
          """.trimIndent(),
        ru =
          """
          "Мост Тха Тон До: прогулка по природному раю"
          Деревянный мост уходит прямо к круговой морской панораме на 360 градусов. Это романтичное место для встречи рассвета, которое обязательно стоит посетить любителям природы и фотографии.
          """.trimIndent(),
        zh =
          """
          “塔通多栈桥：漫步自然天堂”
          走上这座通往 360 度全景海面的宁静木桥。塔通多栈桥是大长岛浪漫的日出观赏地，更是自然爱好者与摄影迷不可错过的宝藏景点。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Where the forest meets the sea at Laem Yang."
      A breathtaking sunset viewpoint tucked away amidst serene nature, offering a panoramic, elevated vista of sparkling waters and an array of islands—a romantic hidden gem not to be missed when visiting Koh Yao Noi.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ที่ที่ผืนป่าบรรจบกับท้องทะเล ณ แหลมยาง"
          จุดชมพระอาทิตย์ตกสุดตระการตาที่ซ่อนตัวท่ามกลางธรรมชาติอันสงบ มอบมุมมองจากที่สูงเหนือผืนน้ำระยิบระยับและหมู่เกาะน้อยใหญ่ ถือเป็นจุดชมวิวสุดโรแมนติกที่ไม่ควรพลาดเมื่อมาเยือนเกาะยาวน้อย
          """.trimIndent(),
        de =
          """
          "Wo der Wald auf das Meer trifft – Laem Yang"
          Ein atemberaubender Aussichtspunkt für den Sonnenuntergang inmitten ruhiger Natur mit weitem Blick über glitzerndes Wasser und zahlreiche Inseln – ein romantischer Geheimtipp auf Koh Yao Noi.
          """.trimIndent(),
        fr =
          """
          "Là où la forêt rencontre la mer à Laem Yang"
          Un point de vue spectaculaire pour le coucher du soleil, niché dans une nature paisible, offrant un panorama surélevé sur les eaux scintillantes et les îles environnantes.
          """.trimIndent(),
        ru =
          """
          "Где лес встречается с морем: мыс Лэм Янг"
          Уединённая смотровая площадка с захватывающими закатами, панорамой искрящегося моря и россыпью островов с высоты — романтичная жемчужина Ко Яо Ной.
          """.trimIndent(),
        zh =
          """
          “林海相拥之处：莱姆扬观景点”
          隐匿于静谧自然中的绝美日落观景点，居高临下俯瞰波光粼粼的海面与群岛风光，是造访大长岛不可错过的浪漫秘境。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Thale Waek Sandbar: Walking on Water in Paradise"
      Experience the magic of the 'Ban Tha Khao Separated Sea'—a stretch of fine white sand that emerges at low tide to connect the islands, offering panoramic views of the Andaman Sea. Here, you can witness the peaceful, authentic, and unspoiled way of life of local fishermen on Koh Yao Noi—an experience worth seeing for yourself.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ทะเลแหวกหาดท่าเขา: เดินกลางทะเลดั่งสรวงสวรรค์"
          สัมผัสมหัศจรรย์ 'ทะเลแหวกบ้านท่าเขา' แนวสันทรายขาวละเอียดที่ปรากฏขึ้นยามน้ำลงเพื่อเชื่อมต่อระหว่างเกาะ พร้อมวิวทะเลอันดามันกว้างไกล และวิถีชีวิตชาวประมงท้องถิ่นที่เรียบง่ายและบริสุทธิ์
          """.trimIndent(),
        de =
          """
          "Thale Waek Sandbank: Spaziergang übers Wasser im Paradies"
          Erleben Sie das Naturphänomen von Ban Tha Khao: Bei Ebbe verbindet eine feine weiße Sandbank die Inseln mit Panoramablick auf die Andamanensee, umgeben vom authentischen Leben der Fischer.
          """.trimIndent(),
        fr =
          """
          "Banc de sable de Thale Waek : marcher sur l'eau"
          Découvrez la magie de la « mer séparée de Ban Tha Khao » : à marée basse, un fin banc de sable blanc relie les îles face à la mer d'Andaman, près du paisible quotidien des pêcheurs locaux.
          """.trimIndent(),
        ru =
          """
          "Песчаная коса Тхале Вэк: прогулка посреди моря"
          Удивительное природное явление в Баан Тха Кхао: во время отлива белоснежная песчаная коса соединяет острова, открывая панораму Андаманского моря и тихую жизнь местных рыбаков.
          """.trimIndent(),
        zh =
          """
          “塔考海滩三岛一线：海中漫步的天堂奇观”
          退潮时分，班塔考海滩会出现一条细腻洁白的沙洲将岛屿相连，展现壮阔的安达曼海景与当地渔民质朴宁静的生活画面，非常值得亲身体验。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Ko Phlong Sandbar: Nature’s Hidden Pathway"
      As the tide recedes, a pristine white sandbar emerges, stretching across the jewel-toned sea. Experience the magical beauty of the "Dragon's Spine" at Koh Phlong—a hidden gem on Koh Yao Noi where you can stroll along the sands amidst a breathtaking 360-degree seascape.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "สันหลังมังกรเกาะพลอง: เส้นทางลับแห่งธรรมชาติ"
          เมื่อน้ำทะเลลดระดับ แนวสันทรายขาวสะอาดจะทอดตัวยาวกลางผืนน้ำสีมรกต ชวนมาสัมผัสความงดงามราวต้องมนต์ของ 'สันหลังมังกรเกาะพลอง' ที่ให้คุณเดินชมวิวทะเลรอบทิศทางแบบ 360 องศา
          """.trimIndent(),
        de =
          """
          "Koh Phlong Sandbank: Ein verborgener Pfad der Natur"
          Bei Ebbe taucht eine makellose weiße Sandbank aus dem smaragdfarbenen Meer auf. Spazieren Sie über den berühmten „Drachenrücken“ von Koh Phlong, umgeben von einem 360-Grad-Meerespanorama.
          """.trimIndent(),
        fr =
          """
          "Banc de sable de Koh Phlong : le sentier caché de la nature"
          À marée basse, un cordon de sable blanc immaculé émerge des eaux turquoise. Promenez-vous sur l'échine du dragon de Koh Phlong au cœur d'un paysage marin à 360 degrés.
          """.trimIndent(),
        ru =
          """
          "Коса Ко Пхлонг: скрытая тропа природы"
          Когда вода отступает, среди бирюзового моря появляется белоснежная песчаная отмель «Хребет дракона». Прогуляйтесь по песку в окружении морского пейзажа на 360 градусов.
          """.trimIndent(),
        zh =
          """
          “帕隆岛龙脊沙洲：自然的隐秘步道”
          随着潮水退去，一条洁白无瑕的沙洲如龙脊般蜿蜒浮现在宝石般的海面之上。漫步其间，尽览 360 度无死角的海岛奇景。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "An island dream come true at Ao Kian!"
      A hidden paradise where fine white sands contrast beautifully with clear, emerald-green waters, all embraced by serene nature. It is a breathtaking sunset spot—perfect for escaping the hustle and bustle to unwind in an atmosphere of true privacy.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ฝันกลางเกาะที่เป็นจริง ณ อ่าวเคียน"
          สรวงสวรรค์อันเงียบสงบที่หาดทรายขาวละเอียดตัดกับน้ำทะเลใสสีมรกตได้อย่างลงตัว โอบล้อมด้วยธรรมชาติบริสุทธิ์ พร้อมวิวพระอาทิตย์ตกสุดประทับใจ เหมาะแก่การพักผ่อนอย่างเป็นส่วนตัว
          """.trimIndent(),
        de =
          """
          "Ein Inseltraum wird wahr in Ao Kian!"
          Ein verstecktes Paradies, in dem feiner weißer Sand auf klares, smaragdgrünes Wasser trifft – ein herrlicher Ort für den Sonnenuntergang und erholsame Ruhe abseits der Massen.
          """.trimIndent(),
        fr =
          """
          "Un rêve insulaire devenu réalité à Ao Kian !"
          Un paradis caché où le sable blanc contraste avec des eaux vert émeraude, bercé par une nature sereine. Un lieu magnifique au coucher du soleil pour se détendre en toute intimité.
          """.trimIndent(),
        ru =
          """
          "Островная мечта наяву в бухте Ао Киан!"
          Укромный райский уголок, где нежный белый песок встречается с прозрачной изумрудной водой. Это прекрасное место для встречи заката и уединённого отдыха наедине с природой.
          """.trimIndent(),
        zh =
          """
          “在奥奇安海湾实现海岛梦想”
          细腻白沙与澄澈祖母绿海水交相辉映，四周被静谧自然环抱。这里是绝佳的日落观赏地，最适合逃离喧嚣、享受私密悠闲时光。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Eemerald-green rice paddies of Koh Yao Noi"
      Lush green rice fields set against a backdrop of limestone mountains and the azure sea—this is the true serenity of Koh Yao Noi, waiting for you to experience it firsthand. Breathe in the fresh, natural air amidst the greenery; here, there is no traffic noise—only the sound of the wind rustling through the rice stalks and a simple, peaceful way of life.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ท้องทุ่งนาสีเขียวมรกตแห่งเกาะยาวน้อย"
          ทุ่งนาเขียวขจีที่ทอดยาวโดยมีฉากหลังเป็นภูเขาหินปูนและทะเลสีคราม คือความเงียบสงบอันเป็นเอกลักษณ์ของเกาะยาวน้อย สูดอากาศบริสุทธิ์ท่ามกลางธรรมชาติ ไร้เสียงจราจร มีเพียงเสียงลมพัดผ่านรวงข้าวและวิถีชีวิตอันเรียบง่าย
          """.trimIndent(),
        de =
          """
          "Smaragdgrüne Reisfelder auf Koh Yao Noi"
          Sattgrüne Reisfelder vor der Kulisse aus Kalksteinfelsen und azurblauem Meer – erleben Sie die Ruhe von Koh Yao Noi hautnah, mit frischer Landluft, ohne Verkehrslärm, nur begleitet vom Rascheln des Windes im Reis.
          """.trimIndent(),
        fr =
          """
          "Rizières vert émeraude de Koh Yao Noi"
          Des rizières verdoyantes avec en toile de fond des falaises calcaires et la mer d'azur : respirez l'air pur loin de toute circulation, bercé uniquement par le souffle du vent dans le riz et la douceur de vivre locale.
          """.trimIndent(),
        ru =
          """
          "Изумрудные рисовые поля Ко Яо Ной"
          Сочные зелёные рисовые поля на фоне известняковых гор и лазурного моря — подлинное умиротворение Ко Яо Ной. Вдохните свежий воздух вдали от городского шума, слушая лишь шелест ветра в колосьях.
          """.trimIndent(),
        zh =
          """
          “大长岛的翠绿稻田风光”
          葱郁稻田以喀斯特石灰岩山峰与蔚蓝大海为背景，展现大长岛最动人的静谧之美。在这里呼吸清新空气，远离车水马龙，只有微风拂过稻浪的声音与淳朴恬淡的田园生活。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Escape to Pa Sai Beach on Koh Yao Noi"
      A secluded, tranquil haven stretches alongside a line of pine trees, offering cool shade, crystal-clear waters, and fine, soft sands. It is the perfect spot for a leisurely stroll in the breeze and for watching a beautiful, romantic sunset, all while experiencing a simple and welcoming local lifestyle.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "พักกายใจที่หาดป่าทราย เกาะยาวน้อย"
          มุมพักผ่อนอันเงียบสงบที่ทอดยาวเคียงคู่แนวทิวสนร่มรื่น น้ำทะเลใสสะอาด และหาดทรายเนียนนุ่ม เหมาะสำหรับเดินเล่นรับลม ชมพระอาทิตย์ตกสุดโรแมนติก และสัมผัสวิถีชีวิตท้องถิ่นที่อบอุ่นเป็นกันเอง
          """.trimIndent(),
        de =
          """
          "Auszeit am Pa Sai Beach auf Koh Yao Noi"
          Ein ruhiger Küstenabschnitt gesäumt von schattigen Kiefern, mit klarem Wasser und feinem Sand. Ideal für entspannte Spaziergänge in der Meeresbrise, romantische Sonnenuntergänge und authentisches Inselleben.
          """.trimIndent(),
        fr =
          """
          "Évasion à la plage de Pa Sai sur Koh Yao Noi"
          Un havre paisible bordé de pins offrant ombre fraîche, eaux limpides et sable doux. L'endroit rêvé pour flâner dans la brise marine et admirer un coucher de soleil romantique au contact de la vie locale.
          """.trimIndent(),
        ru =
          """
          "Уединение на пляже Па Сай, Ко Яо Ной"
          Спокойный берег вдоль тенистых сосен с кристально чистой водой и мягким песком. Прекрасное место для прогулок под морским бризом, романтичных закатов и знакомства с гостеприимным укладом острова.
          """.trimIndent(),
        zh =
          """
          “逃离喧嚣，前往大长岛帕赛海滩”
          这片幽静海滩沿成排松树延伸，带来清凉树荫、澄澈海水与细腻柔软的白沙。无论是迎风漫步、欣赏浪漫日落，还是感受友善淳朴的当地生活，这里都再合适不过。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Discover the Hidden Paradise of Ko Phak Bia"
      Experience the tranquility and crystal-clear waters of Koh Phak Bia—a hidden gem in Phang Nga Bay where you can unwind amidst pristine nature, undisturbed by crowds.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ค้นพบสวรรค์ลับแห่งเกาะผักเบี้ย"
          สัมผัสความเงียบสงบและน้ำทะเลใสราวกระจกของเกาะผักเบี้ย อัญมณีกลางอ่าวพังงาที่คุณสามารถพักผ่อนท่ามกลางธรรมชาติอันบริสุทธิ์ได้อย่างเต็มที่
          """.trimIndent(),
        de =
          """
          "Entdecken Sie das versteckte Paradies Ko Phak Bia"
          Genießen Sie die Ruhe und das kristallklare Wasser von Koh Phak Bia – ein Geheimtipp in der Phang-Nga-Bucht, ideal zum Entspannen inmitten unberührter Natur.
          """.trimIndent(),
        fr =
          """
          "Découvrez le paradis caché de Ko Phak Bia"
          Profitez du calme et des eaux cristallines de Koh Phak Bia, un joyau préservé de la baie de Phang Nga pour se ressourcer loin des foules.
          """.trimIndent(),
        ru =
          """
          "Откройте скрытый рай Ко Пхак Биа"
          Ощутите покой и прозрачность вод острова Ко Пхак Биа — тихой жемчужины залива Пханг Нга, где можно отдохнуть вдали от толп туристов.
          """.trimIndent(),
        zh =
          """
          “探索帕克比亚岛的隐世天堂”
          感受攀牙湾隐秘明珠帕克比亚岛的宁静与水晶般清澈的海水，在未受人群打扰的纯净自然中彻底放松身心。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Breathtaking tropical island on Koh Hong"
      A seaside paradise in Krabi, tucked away behind towering limestone cliffs. Paddle through the narrow passage to discover a natural, secret 'chamber'—a crystal-clear, emerald-green lagoon framed by mountains and lush forest. It offers a sense of serenity and seclusion, with breathtaking beauty that feels like stepping into another world where time slows down—a place you simply must experience for yourself.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "เกาะห้อง: เกาะสวรรค์เขตร้อนอันตระการตา"
          สวรรค์แห่งทะเลกระบี่ที่ซ่อนตัวอยู่หลังผาหินปูนสูงตระหง่าน พายคายัคผ่านช่องผาแคบเข้าสู่ 'ห้องโถง' ธรรมชาติอันงดงาม พบกับทะเลสาบน้ำเค็มสีมรกตใสที่โอบล้อมด้วยขุนเขาและป่าไม้เขียวขจี ดั่งหลุดเข้าไปอีกโลกหนึ่งที่เวลาเดินช้าลง
          """.trimIndent(),
        de =
          """
          "Atemberaubendes Tropenparadies auf Koh Hong"
          Ein Inseljuwel in Krabi hinter hohen Kalksteinfelsen. Paddeln Sie durch den schmalen Zugang in eine versteckte Lagune mit smaragdgrünem Wasser, umgeben von Bergen und Dschungel – eine Welt, in der die Zeit stillzustehen scheint.
          """.trimIndent(),
        fr =
          """
          "Île tropicale époustouflante à Koh Hong"
          Un paradis caché derrière d'imposantes falaises calcaires à Krabi. Pagayez à travers l'étroit passage pour découvrir une lagune secrète couleur émeraude cernée de montagnes et de forêt tropicale.
          """.trimIndent(),
        ru =
          """
          "Захватывающий тропический остров Ко Хонг"
          Морской рай в Краби, укрытый за высокими известняковыми скалами. Проплывите через узкий проход в тайную природную лагуну с изумрудной водой в окружении гор и тропического леса — место, где время словно замирает.
          """.trimIndent(),
        zh =
          """
          “甲米宏岛：令人屏息的热带海岛秘境”
          藏身于巍峨石灰岩峭壁之后的世外桃源。划船穿过狭窄岩门，便会发现被群山与翠绿森林环抱的天然秘境“海之厅堂”——澄澈的祖母绿泻湖如梦似幻，仿佛步入时光静止的另一个世界。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Escape to Koh Kudu"
      A secret island paradise off the northern coast of Koh Yao Noi, embraced by magnificent limestone cliffs, crystal-clear waters, and a serene white-sand beach. Here, you can experience nature in its purest, most exclusive form—whether by kayaking around the islets or simply lounging to the sound of waves and a cool breeze—recharging your spirit like never before.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "หลีกหนีความวุ่นวายสู่เกาะกูดูใหญ่"
          เกาะสวรรค์ลับทางตอนเหนือของเกาะยาวน้อยที่โอบล้อมด้วยหน้าผาหินปูนตระการตา น้ำทะเลใสสะอาด และหาดทรายขาวเงียบสงบ ให้คุณได้พายคายัคชมหมู่เกาะหรือนอนฟังเสียงคลื่นและสายลมเย็นอย่างเต็มอิ่ม
          """.trimIndent(),
        de =
          """
          "Auszeit auf Koh Kudu"
          Ein geheimes Inselparadies vor der Nordküste von Koh Yao Noi, eingerahmt von imposanten Kalksteinfelsen, klarem Wasser und ruhigem weißem Sandstrand – ideal zum Kajakfahren oder Entspannen beim Rauschen der Wellen.
          """.trimIndent(),
        fr =
          """
          "Évasion vers Koh Kudu"
          Une île paradisiaque secrète au nord de Koh Yao Noi, bordée de falaises calcaires spectaculaires, d'eaux limpides et d'une plage de sable blanc paisible. Idéale pour le kayak ou le farniente au rythme des vagues.
          """.trimIndent(),
        ru =
          """
          "Побег на остров Ко Куду"
          Тайный островной рай у северного побережья Ко Яо Ной с величественными известняковыми скалами, чистейшей водой и тихим белым пляжем — идеален для каякинга и полной перезагрузки.
          """.trimIndent(),
        zh =
          """
          “逃离喧嚣，前往库杜岛”
          位于大长岛北部海岸外的隐秘海岛，周围矗立着壮丽的石灰岩峭壁，拥有清澈海水与宁静白沙滩。无论划皮划艇环岛探索，还是伴着海浪声与清风小憩，都能让人焕然一新。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Escape to Koh Lao Lading"
      A hidden paradise in the Andaman Sea—a small cove cradled by towering limestone cliffs. It boasts a beach of powdery white sand that feels soft underfoot and crystal-clear emerald waters where schools of small fish are visible. The atmosphere is serene and private, perfect for simply lying back to listen to the sound of the waves or diving in for some snorkeling to experience nature in its pristine state. It is a place that makes every visitor fall in love, leaving them reluctant to ever leave.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "หลีกหนีสู่เกาะเหลาลาดิง"
          สวรรค์ที่ซ่อนตัวกลางทะเลอันดามัน อ่าวเล็กๆ ที่โอบล้อมด้วยผาหินปูนสูงใหญ่ โดดเด่นด้วยหาดทรายขาวเนียนนุ่มเท้าและน้ำทะเลสีมรกตใสจนมองเห็นฝูงปลาน้อยใหญ่ บรรยากาศเงียบสงบเป็นส่วนตัว เหมาะทั้งนอนฟังเสียงคลื่นและดำน้ำตื้นชมธรรมชาติอันสมบูรณ์
          """.trimIndent(),
        de =
          """
          "Auszeit auf Koh Lao Lading"
          Eine versteckte Bucht in der Andamanensee, umrahmt von hohen Kalksteinfelsen, mit puderfeinem weißen Sand und klarem smaragdgrünem Wasser voller kleiner Fische – perfekt zum Schnorcheln und Entspannen in ruhiger Atmosphäre.
          """.trimIndent(),
        fr =
          """
          "Évasion à Koh Lao Lading"
          Une petite crique secrète de la mer d'Andaman entourée d'imposantes falaises calcaires, avec du sable blanc poudreux et des eaux émeraude peuplées de poissons, idéale pour la baignade et le snorkeling.
          """.trimIndent(),
        ru =
          """
          "Отдых на острове Ко Лао Ладинг"
          Укромная бухта в Андаманском море среди высоких известняковых скал с мягким белым песком и прозрачной изумрудной водой, где видны стайки рыб — идеальное место для снорклинга и отдыха.
          """.trimIndent(),
        zh =
          """
          “探访老拉丁岛隐秘海湾”
          安达曼海的一处隐世天堂，高耸的石灰岩峭壁环抱着柔和细腻的白沙滩与晶莹碧绿的海水，小鱼群清晰可见。无论静卧听涛还是浮潜赏鱼，都让人流连忘返。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Discover Laem Had Beach"
      Thailand’s very own Maldives—a paradise amidst the vast sea, featuring the magical "Talay Waek" (Separated Sea). Here, a winding stretch of silky-smooth white sand extends for kilometers across waters as clear as glass. At low tide, you can stroll along this natural causeway as if walking on a bridge across the ocean, enjoying the cool sea breeze and a peaceful, 360-degree panoramic view far removed from the hustle and bustle. It is the perfect spot to unwind, let your mind drift, and snap chic photos from every angle. One look at the real thing, and you’ll be eager to pack your bags and book a trip to experience it firsthand!
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ค้นพบความงามของหาดแหลมหาด"
          มัลดีฟส์เมืองไทยกลางทะเลอันดามัน โดดเด่นด้วยปรากฏการณ์ 'ทะเลแหวก' ที่แนวสันทรายขาวละเอียดทอดยาวคดเคี้ยวกลางผืนน้ำใสราวกระจก ยามน้ำลงสามารถเดินเล่นราวกับเดินบนสะพานกลางทะเล ชมวิวพาโนรามา 360 องศาและสายลมเย็นสบาย เป็นจุดถ่ายรูปสุดประทับใจที่คุณต้องมาสัมผัสด้วยตัวเอง
          """.trimIndent(),
        de =
          """
          "Entdecken Sie den Laem Had Beach"
          Thailands eigene Malediven mit dem faszinierenden Naturphänomen „Talay Waek“: Bei Ebbe zieht sich eine kilometerlange, seidenweiche Sandzunge durch glasklares Wasser. Spazieren Sie wie auf einer Brücke übers Meer und genießen Sie den 360-Grad-Rundumblick.
          """.trimIndent(),
        fr =
          """
          "Découvrez la plage de Laem Had"
          Les « Maldives de la Thaïlande » avec le phénomène magique de « Talay Waek » : à marée basse, un long ruban de sable blanc soyeux s'étend sur des eaux limpides, offrant une promenade unique et une vue panoramique à 360 degrés.
          """.trimIndent(),
        ru =
          """
          "Откройте пляж Лэм Хад"
          Тайские Мальдивы с волшебным явлением «Талай Вэк»: во время отлива белоснежная песчаная коса тянется на километры среди прозрачной воды, словно мост посреди океана с обзором на 360 градусов.
          """.trimIndent(),
        zh =
          """
          “探索莱姆哈德海滩”
          被誉为“泰国小马尔代夫”，这里有神奇的“海中分流”沙洲奇观。退潮时，丝滑洁白的长长沙滩绵延入海，仿佛漫步在海洋中的天然长桥，享受清凉海风与 360 度绝美海景，怎么拍都像明信片。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Tha Khao Waterfall: A refreshing oasis amidst the azure Andaman Sea"
      Tucked away amidst a tranquil, lush green forest, this waterfall is a hidden natural oasis on Koh Yao Noi—ready to welcome you with cool, refreshing waters and pure, unadulterated vitality.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "น้ำตกท่าเขา: โอเอซิสอันสดชื่นกลางทะเลอันดามัน"
          ซ่อนตัวอยู่ท่ามกลางผืนป่าเขียวขจีอันเงียบสงบ น้ำตกท่าเขาคือโอเอซิสธรรมชาติที่ซ่อนอยู่บนเกาะยาวน้อย พร้อมต้อนรับคุณด้วยสายน้ำเย็นฉ่ำและความสดชื่นบริสุทธิ์ของป่าไม้
          """.trimIndent(),
        de =
          """
          "Tha Khao Wasserfall: Eine erfrischende Oase inmitten der Andamanensee"
          Versteckt in einem ruhigen, üppigen Wald erwartet Sie dieser kleine Wasserfall auf Koh Yao Noi mit kühlem, erfrischendem Wasser und purer Naturkraft.
          """.trimIndent(),
        fr =
          """
          "Cascade de Tha Khao : une oasis de fraîcheur"
          Nichée dans une forêt verdoyante et paisible, cette cascade est une oasis naturelle cachée sur Koh Yao Noi qui vous accueille avec ses eaux fraîches et vivifiantes.
          """.trimIndent(),
        ru =
          """
          "Водопад Тха Кхао: освежающий оазис посреди Андаманского моря"
          Скрытый среди тихого тропического леса водопад на Ко Яо Ной встречает гостей прохладной водой и заряжает живой энергией природы.
          """.trimIndent(),
        zh =
          """
          “塔考瀑布：碧海环抱中的清凉绿洲”
          隐匿于静谧茂密的翠绿森林之中，塔考瀑布是大长岛上一处天然秘密绿洲，清凉甘冽的溪水为您带来最纯粹的自然活力。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Little Long Beach"
      A secluded, peaceful beach stretching along the coast, featuring crystal-clear emerald waters and shaded by rows of pine trees. The standout highlight is the breathtaking sunset view behind Koh Hong. It is the perfect spot to escape the hustle and bustle and truly unwind.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "หาดยาว (Little Long Beach)"
          ชายหาดอันเงียบสงบและเป็นส่วนตัวทอดยาวริมฝั่งทะเล น้ำใสสีมรกตและร่มรื่นด้วยแนวทิวสน จุดเด่นคือวิวพระอาทิตย์ตกสุดงดงามด้านหลังเกาะห้อง เหมาะอย่างยิ่งสำหรับการหลีกหนีความวุ่นวายมาพักผ่อนอย่างแท้จริง
          """.trimIndent(),
        de =
          """
          "Little Long Beach"
          Ein ruhiger, abgelegener Strand mit smaragdgrünem Wasser im Schatten hoher Kiefern. Das Highlight ist der traumhafte Sonnenuntergang hinter Koh Hong – ideal zum Abschalten.
          """.trimIndent(),
        fr =
          """
          "Little Long Beach"
          Une plage isolée et paisible baignée d'eaux vert émeraude et ombragée par des pins, réputée pour ses couchers de soleil spectaculaires derrière Koh Hong.
          """.trimIndent(),
        ru =
          """
          "Литл Лонг Бич (Хаад Яо)"
          Уединённый спокойный пляж с прозрачной изумрудной водой в тени сосен. Главная изюминка — потрясающие закаты за островом Ко Хонг, идеальное место для тихого отдыха.
          """.trimIndent(),
        zh =
          """
          “小长滩（Little Long Beach）”
          一片静谧幽深的海岸沙滩，拥有澄澈的祖母绿海水与成排清凉松林。最大亮点是日落时分宏岛背后绚丽壮观的晚霞，是真正放松身心的好去处。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Big Tree Koh Yao Noi"
      A centuries-old natural treasure stands tall and majestic, spreading its branches to cast a lush green shade amidst a rainforest atmosphere that remains abundant and pristine.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "ต้นไม้ใหญ่ เกาะยาวน้อย"
          มรดกทางธรรมชาติอายุหลายร้อยปีที่ยืนตระหง่านอย่างสง่างาม แผ่กิ่งก้านให้ร่มเงาเขียวขจีท่ามกลางบรรยากาศป่าฝนที่ยังคงความอุดมสมบูรณ์และบริสุทธิ์
          """.trimIndent(),
        de =
          """
          "Der Große Baum von Koh Yao Noi"
          Ein jahrhundertealtes Naturdenkmal, das majestätisch im üppigen, unberührten Regenwald aufragt und weiten, kühlen Schatten spendet.
          """.trimIndent(),
        fr =
          """
          "Le Grand Arbre de Koh Yao Noi"
          Un trésor naturel centenaire qui se dresse majestueusement et déploie ses branches au cœur d'une forêt tropicale luxuriante et préservée.
          """.trimIndent(),
        ru =
          """
          "Большое дерево Ко Яо Ной"
          Многовековое природное сокровище величественно возвышается среди нетронутого тропического леса, укрывая густой зелёной тенью.
          """.trimIndent(),
        zh =
          """
          “大长岛千年古树”
          这棵历经数百年沧桑的自然瑰宝巍然屹立，枝繁叶茂地庇荫着整片原始繁茂的热带雨林。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Holy Spring Water"
      Discover the amazing, hidden wonder of Koh Yao Noi: three crystal-clear freshwater pools nestled amidst the salty sea. Come and witness this natural marvel—and the sacred legends surrounding it—with your own eyes at least once.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "บ่อน้ำศักดิ์สิทธิ์"
          ค้นพบความมหัศจรรย์ที่ซ่อนอยู่บนเกาะยาวน้อย บ่อน้ำจืดใสสะอาด 3 บ่อที่ผุดขึ้นท่ามกลางน้ำทะเลเค็ม มาสัมผัสปรากฏการณ์ธรรมชาติและตำนานความศักดิ์สิทธิ์ด้วยตาของคุณเองสักครั้ง
          """.trimIndent(),
        de =
          """
          "Die Heilige Süßwasserquelle"
          Entdecken Sie ein faszinierendes Naturwunder auf Koh Yao Noi: drei glasklare Süßwasserbecken inmitten des salzigen Meeres – umgeben von alten Insellegenden.
          """.trimIndent(),
        fr =
          """
          "La Source d'Eau Sacrée"
          Découvrez une merveille étonnante de Koh Yao Noi : trois bassins d'eau douce limpide nichés en bord de mer salée, entourés de légendes locales sacrées.
          """.trimIndent(),
        ru =
          """
          "Священный пресный источник"
          Удивительное чудо Ко Яо Ной: три кристально чистых пресных родника прямо посреди солёного моря, окутанные местными священными легендами.
          """.trimIndent(),
        zh =
          """
          “大长岛圣泉”
          探访大长岛隐藏的自然奇观：三眼清澈甘甜的淡水泉眼竟然涌现于咸涩的大海之畔，亲眼见证大自然的奇迹与当地流传的神圣传说。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Mankei Bay"
      A secluded, tranquil beach tucked away amidst pristine nature, distinguished by its fine white sands contrasting with clear, azure waters and surrounded by lush green mountains. It is one of the most beautiful and romantic spots to watch the sunset. The atmosphere is quiet and private—perfect for unwinding, healing the soul, and truly experiencing the beauty of nature in its authentic state.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "อ่าวหาดโต๊ะบวช (Mankei Bay)"
          ชายหาดอันเงียบสงบและเป็นส่วนตัวท่ามกลางธรรมชาติบริสุทธิ์ โดดเด่นด้วยทรายขาวละเอียดตัดกับน้ำทะเลสีฟ้าคราม โอบล้อมด้วยขุนเขาเขียวขจี เป็นหนึ่งในจุดชมพระอาทิตย์ตกที่สวยและโรแมนติกที่สุด เหมาะสำหรับการพักผ่อนและฟื้นฟูจิตใจท่ามกลางธรรมชาติอย่างแท้จริง
          """.trimIndent(),
        de =
          """
          "Mankei Bay"
          Eine abgelegene, ruhige Bucht inmitten unberührter Natur mit feinem weißen Sand, azurblauem Wasser und grünen Bergen – einer der schönsten und romantischsten Plätze für den Sonnenuntergang.
          """.trimIndent(),
        fr =
          """
          "Baie de Mankei"
          Une plage secrète et paisible au cœur d'une nature intacte, alliant sable blanc fin, eaux azur et collines verdoyantes. Un cadre intime et romantique pour admirer le coucher du soleil.
          """.trimIndent(),
        ru =
          """
          "Бухта Манкей (Хаад То Буат)"
          Укромный тихий пляж с мелким белым песком, лазурной водой и зелёными горами вокруг. Одно из самых романтичных мест на острове для уединения и любования закатом.
          """.trimIndent(),
        zh =
          """
          “曼凯湾（Mankei Bay）”
          隐匿在原始自然怀抱中的幽静海湾，细腻白沙与澄澈蔚蓝的海水相映成趣，四周青山环绕，是岛上最美、最浪漫的日落观赏地之一，适合彻底放空心灵。
          """.trimIndent(),
      ),
    normalizeDescriptionKey(
      """
      "Mangrove beach"
      Where lush mangrove forests meet fine white sands, a striking vista of islands large and small unfolds across Phang Nga Bay. This is a tranquil, hidden gem on Koh Yao Noi—a place to experience nature up close and capture memorable moments amidst a truly unique atmosphere.
      """.trimIndent()
    ) to
      TranslatedDescriptionBundle(
        th =
          """
          "หาดป่าชายเลน"
          จุดบรรจบระหว่างผืนป่าโกงกางอันอุดมสมบูรณ์กับหาดทรายขาวละเอียด พร้อมวิวหมู่เกาะน้อยใหญ่เรียงรายกลางอ่าวพังงา สถานที่ลับอันเงียบสงบบนเกาะยาวน้อยให้คุณได้ใกล้ชิดธรรมชาติและเก็บภาพความทรงจำสุดพิเศษ
          """.trimIndent(),
        de =
          """
          "Mangrove Beach"
          Wo üppige Mangrovenwälder auf feinen weißen Sand treffen und sich ein eindrucksvolles Panorama der Inseln in der Phang-Nga-Bucht eröffnet – ein ruhiger Geheimtipp für besondere Naturmomente.
          """.trimIndent(),
        fr =
          """
          "Plage de la Mangrove"
          Là où les mangroves luxuriantes rencontrent le sable blanc fin face aux îles de la baie de Phang Nga : un joyau discret de Koh Yao Noi pour vivre la nature au plus près.
          """.trimIndent(),
        ru =
          """
          "Мангрова-Бич (Пляж мангрового леса)"
          Место, где густые мангровые леса встречаются с белым песком, а впереди открывается живописная панорама островов залива Пханг Нга — тихая природная жемчужина Ко Яо Ной.
          """.trimIndent(),
        zh =
          """
          “红树林海滩（Mangrove Beach）”
          翠绿茂密的红树林与细腻白沙在此交汇，前方展开攀牙湾大小岛屿交错的壮观画卷，是大长岛上可以近距离感受自然、定格难忘瞬间的静谧秘境。
          """.trimIndent(),
      ),
  )
