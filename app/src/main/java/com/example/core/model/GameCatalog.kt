package com.example.core.model

import com.example.core.model.GameCategory.*

/**
 * Complete catalog of all 100 unique offline brain training games (10 categories × 10 games).
 * Every ID maps directly to a distinct interactive composable engine in GameRouter.
 */
object GameCatalog {

    val avatars: List<PlayerAvatar> = listOf(
        PlayerAvatar(0, "◈", "Prism"),
        PlayerAvatar(1, "⬡", "Hexa"),
        PlayerAvatar(2, "✦", "Spark"),
        PlayerAvatar(3, "◉", "Focus"),
        PlayerAvatar(4, "△", "Delta"),
        PlayerAvatar(5, "❖", "Nexus"),
        PlayerAvatar(6, "◐", "Orbit"),
        PlayerAvatar(7, "⬢", "Core"),
    )

    val allGames: List<GameDefinition> = listOf(
        // CATEGORY 1: MEMORY & RECALL (1..10)
        GameDefinition(1, MEMORY, "Memory Cards", "मेमोरी कार्ड्स", "Flip cards and match all identical pairs in minimum moves.", "कार्ड पलटें और कम चालों में सभी समान जोड़े मिलाएँ।", "Pair Match", "जोड़ा मिलान"),
        GameDefinition(2, MEMORY, "Sequence Recall", "अनुक्रम स्मृति", "Watch the tiles light up, then tap them back in exact order.", "टाइल चमकते हुए देखें और उसी क्रम में टैप करें।", "Tile Order", "क्रम याद"),
        GameDefinition(3, MEMORY, "Number Memory", "संख्या स्मृति", "Memorize the flashed number sequence and type it accurately.", "चमकने वाले अंक याद रखें और सही संख्या दर्ज करें।", "Digit Span", "अंक स्मृति"),
        GameDefinition(4, MEMORY, "Pattern Memory", "पैटर्न स्मृति", "Study the glowing cells on the grid, then recreate the pattern.", "ग्रिड पर चमकते खाने याद रखें और पैटर्न दोबारा बनाएँ।", "Grid Flash", "ग्रिड पैटर्न"),
        GameDefinition(5, MEMORY, "Face Recall", "चेहरा स्मृति", "Remember each stylized portrait and name, then identify who matches.", "प्रत्येक चित्र और नाम याद रखें, फिर सही पहचान चुनें।", "Name & Face", "नाम और चेहरा"),
        GameDefinition(6, MEMORY, "Word Recall", "शब्द स्मृति", "Read the word list briefly, then select which words appeared.", "शब्द सूची को संक्षेप में पढ़ें, फिर दिखाए गए शब्द चुनें।", "Verbal List", "शब्द सूची"),
        GameDefinition(7, MEMORY, "Object Recall", "वस्तु स्मृति", "Observe the objects inside the tray, then spot which one changed or vanished.", "वस्तुओं को ध्यान से देखें, फिर बताएं कौन सी वस्तु बदली या गायब हुई।", "Spot Change", "बदलाव पहचानें"),
        GameDefinition(8, MEMORY, "Grid Memory", "ग्रिड संख्या स्मृति", "Memorize positions of numbered tiles, then tap them from 1 upward after hiding.", "अंकों वाले खानों की स्थिति याद रखें और छिपने के बाद 1 से क्रम में टैप करें।", "Chimp Test", "क्रमिक ग्रिड"),
        GameDefinition(9, MEMORY, "Audio Memory", "ध्वनि स्मृति", "Listen to the tone melody (and watch bars), then replay the notes in order.", "सुरों की धुन सुनें और उसी क्रम में बटन टैप करके दोहराएँ।", "Tone Echo", "स्वर अनुक्रम", usesAudio = true),
        GameDefinition(10, MEMORY, "Dual Memory", "दोहरी स्मृति", "Track both tile color AND number shown briefly, then answer both questions.", "टाइल का रंग और अंक दोनों याद रखें, फिर दोनों प्रश्नों के उत्तर दें।", "Color + Digit", "रंग + अंक"),

        // CATEGORY 2: LOGIC & REASONING (11..20)
        GameDefinition(11, LOGIC, "Sudoku", "सुडोकू", "Fill empty cells so every row, column and box holds unique digits.", "खाली खाने भरें ताकि हर पंक्ति, स्तंभ और बॉक्स में अंक दोहराएँ नहीं।", "Grid Logic", "ग्रिड तर्क", timed = true),
        GameDefinition(12, LOGIC, "Nonogram", "नोनोग्राम", "Use row and column clue numbers to shade the exact hidden picture grid.", "पंक्ति और स्तंभ संकेतों से सही खाने रंगकर छिपी आकृति बनाएँ।", "Picross", "चित्र तर्क", timed = true),
        GameDefinition(13, LOGIC, "Logic Grid", "लॉजिक ग्रिड", "Read the clues carefully and match each person to their unique item.", "संकेतों को ध्यान से पढ़ें और प्रत्येक व्यक्ति को सही वस्तु से जोड़ें।", "Clue Matrix", "संकेत मिलान"),
        GameDefinition(14, LOGIC, "Number Sequence", "संख्या अनुक्रम", "Deduce the mathematical rule and choose the next number in the series.", "नियम को पहचानें और श्रृंखला की अगली संख्या चुनें।", "Series Rule", "श्रृंखला नियम"),
        GameDefinition(15, LOGIC, "Odd One Out", "विषम पहचानें", "Find the one item that breaks the hidden logical rule of the group.", "वह एक विकल्प चुनें जो समूह के नियम से अलग हो।", "Rule Break", "अलग चुनें"),
        GameDefinition(16, LOGIC, "True or False Logic", "सत्य या असत्य तर्क", "Evaluate logical premises and decide whether the conclusion is strictly valid.", "कथनों का विश्लेषण करें और बताएं कि निष्कर्ष सही है या गलत।", "Syllogism", "न्याय तर्क"),
        GameDefinition(17, LOGIC, "Missing Number", "लुप्त संख्या", "Solve the relationship between grid rows and columns to find the missing value.", "पंक्ति और स्तंभ के संबंध से लुप्त संख्या ज्ञात करें।", "Matrix Math", "मैट्रिक्स अंक"),
        GameDefinition(18, LOGIC, "River Crossing", "नदी पार पहेली", "Carry every traveler across safely without leaving forbidden pairs alone.", "सभी यात्रियों को सुरक्षित पार ले जाएँ, गलत जोड़ी को अकेला न छोड़ें।", "Safe Ferry", "सुरक्षित नौका", timed = false),
        GameDefinition(19, LOGIC, "Tower of Hanoi", "टावर ऑफ हनोई", "Move the entire disc stack to the target peg; never place a larger disc on a smaller one.", "सभी डिस्क दाएँ खंभे पर ले जाएँ; बड़ी डिस्क छोटी पर न रखें।", "Peg Moves", "डिस्क पहेली", timed = false),
        GameDefinition(20, LOGIC, "Deduction Master", "निगमन मास्टर", "Crack the secret code using exact & partial match feedback clues after each guess.", "प्रत्येक अनुमान के संकेतों से छिपा हुआ रंग/अंक कोड तोड़ें।", "Code Breaker", "कोड क्रैकर"),

        // CATEGORY 3: FOCUS & ATTENTION (21..30)
        GameDefinition(21, FOCUS, "Target Finder", "लक्ष्य खोजक", "Spot and tap every hidden target symbol among dense distractors quickly.", "अनेक प्रतीकों के बीच से लक्ष्य प्रतीक को जल्दी खोजकर टैप करें।", "Symbol Hunt", "प्रतीक खोज"),
        GameDefinition(22, FOCUS, "Stroop Challenge", "स्ट्रूप चुनौती", "Tap the INK COLOR of the word, ignoring what the word text says.", "शब्द को अनदेखा करें और शब्द की स्याही का रंग चुनें।", "Ink vs Word", "स्याही रंग"),
        GameDefinition(23, FOCUS, "Selective Attention", "चयनात्मक ध्यान", "Check whether the center arrow matches the target direction while flanking arrows distract.", "आस-पास के तीरों को अनदेखा करें और केवल केंद्र तीर की दिशा चुनें।", "Flanker Test", "केंद्र तीर"),
        GameDefinition(24, FOCUS, "Distraction Filter", "विकर्षण फ़िल्टर", "Count ONLY the target color shapes flashing on screen while ignoring all decoys.", "स्क्रीन पर दिखने वाले केवल लक्ष्य रंग के आकार गिनें।", "Count Filter", "लक्ष्य गिनें"),
        GameDefinition(25, FOCUS, "Visual Search", "दृश्य खोज", "Scan the matrix and tap the single rotated or modified glyph.", "मैट्रिक्स में एकमात्र बदले या मुड़े हुए प्रतीक को ढूँढकर टैप करें।", "Find Unique", "एकल भिन्न"),
        GameDefinition(26, FOCUS, "Number Hunt", "संख्या खोज", "Tap numbers sequentially from 1 upward across the shuffled Schulte grid.", "बिखरी हुई तालिका में 1 से बढ़ते क्रम में सभी अंक जल्दी टैप करें।", "Schulte Grid", "शुल्टे ग्रिड"),
        GameDefinition(27, FOCUS, "Letter Hunt", "अक्षर खोज", "Scan the letter field and tap every occurrence of the requested letter.", "अक्षरों की ग्रिड में मांगे गए सभी अक्षर चुनें।", "Scan Grid", "अक्षर स्कैन"),
        GameDefinition(28, FOCUS, "Color Focus", "रंग एकाग्रता", "Spot the single tile with a subtly different shade before time runs out.", "थोड़े अलग रंग वाली एकमात्र टाइल को पहचानकर टैप करें।", "Shade Delta", "सूक्ष्म रंग"),
        GameDefinition(29, FOCUS, "Sustained Focus", "निरंतर ध्यान", "Tap ONLY when the rare target badge appears; avoid false alarms during the stream.", "केवल लक्ष्य संकेत दिखने पर टैप करें; गलत टैप से बचें।", "Vigilance", "सतर्कता"),
        GameDefinition(30, FOCUS, "Attention Switch", "ध्यान परिवर्तन", "Rule alternates between 'Larger Value' and 'More Digits'—switch instantly!", "नियम 'बड़ा मान' और 'अधिक रंग/गिनती' के बीच बदलता है—तुरंत अनुकूल हों।", "Rule Shift", "नियम बदलाव"),

        // CATEGORY 4: MATHEMATICS (31..40)
        GameDefinition(31, MATH, "Quick Addition", "त्वरित जोड़", "Solve rapid-fire addition problems to build combos and speed bonus.", "तेज़ी से जोड़ के प्रश्न हल करें और कॉम्बो बोनस पाएँ।", "Fast Sum", "तेज जोड़"),
        GameDefinition(32, MATH, "Quick Subtraction", "त्वरित घटाव", "Calculate subtraction differences quickly and accurately.", "तेज़ और सटीक घटाव हल करें।", "Fast Diff", "तेज घटाव"),
        GameDefinition(33, MATH, "Multiplication Rush", "गुणा दौड़", "Race the clock with dynamic multiplication tables and products.", "समय से पहले गुणा के प्रश्न हल करें।", "Times Rush", "गुणा गति"),
        GameDefinition(34, MATH, "Division Challenge", "भाग चुनौती", "Solve exact integer division problems before the countdown ends.", "सटीक भाग के प्रश्न जल्दी हल करें।", "Exact Div", "सटीक भाग"),
        GameDefinition(35, MATH, "Math Equation", "गणित समीकरण", "Solve for the unknown X in balanced linear equations.", "समीकरण में अज्ञात X का सही मान ज्ञात करें।", "Solve X", "X खोजें"),
        GameDefinition(36, MATH, "Missing Operator", "लुप्त चिह्न", "Choose +, −, ×, or ÷ to make the mathematical equation true.", "समीकरण सही बनाने के लिए सही गणित चिह्न चुनें।", "Pick Sign", "सही चिह्न"),
        GameDefinition(37, MATH, "Number Comparison", "संख्या तुलना", "Quickly pick which side evaluates to the greater value (Left, Right, or Equal).", "जल्दी बताएं कि बायाँ भाग बड़ा है, दायाँ बड़ा है या बराबर है।", "Compare", "तुलना करें"),
        GameDefinition(38, MATH, "Mental Math", "मानसिक गणित", "Follow a multi-step arithmetic chain mentally and enter the final total.", "कई चरणों वाला गणित मन में हल करके अंतिम उत्तर चुनें।", "Chain Calc", "क्रमिक गणना"),
        GameDefinition(39, MATH, "Fraction Master", "भिन्न मास्टर", "Compare, simplify and add fractions with crystal precision.", "भिन्नों की तुलना, सरलीकरण और जोड़ हल करें।", "Fractions", "भिन्न कौशल"),
        GameDefinition(40, MATH, "Math Marathon", "गणित मैराथन", "Survive an escalating endurance mix of all arithmetic operations.", "सभी गणित संक्रियाओं की लगातार चुनौती पार करें।", "Endurance", "गणित दौड़"),

        // CATEGORY 5: SPEED & REACTION (41..50)
        GameDefinition(41, SPEED, "Reaction Test", "प्रतिक्रिया परीक्षण", "Wait for the deep navy pad to flash emerald, then tap instantly!", "पैनल के हरा होते ही तुरंत टैप करें।", "Ms Reflex", "मिलीसेकंड"),
        GameDefinition(42, SPEED, "Tap Rush", "टैप रश", "Hit every lit target node as fast as it hops across the arena.", "जगमगाते लक्ष्य को स्क्रीन पर जितनी जल्दी हो सके टैप करें।", "Target Pop", "तेज टैप"),
        GameDefinition(43, SPEED, "Color Reaction", "रंग प्रतिक्रिया", "Tap the button matching the live banner color in a split second.", "ऊपर दिखाए गए रंग से मेल खाता बटन तुरंत दबाएँ।", "Color Hit", "रंग टैप"),
        GameDefinition(44, SPEED, "Fast Match", "त्वरित मिलान", "Decide quickly: does the current symbol match the previous symbol?", "जल्दी बताएं: क्या वर्तमान प्रतीक पिछले प्रतीक के समान है?", "Same/Diff", "समान/भिन्न"),
        GameDefinition(45, SPEED, "Number Flash", "संख्या फ्लैश", "A number flashes for a fraction of a second—capture and pick it!", "एक पल के लिए दिखने वाली संख्या पहचानकर चुनें।", "Brief Flash", "क्षणिक झलक"),
        GameDefinition(46, SPEED, "Quick Decision", "त्वरित निर्णय", "Classify each rapid card as Even/Odd or Vowel/Consonant against the timer.", "समय रहते कार्ड को सम/विषम या श्रेणी के अनुसार वर्गीकृत करें।", "Binary Sort", "तेज चुनाव"),
        GameDefinition(47, SPEED, "Reflex Master", "रिफ्लेक्स मास्टर", "Tap glowing blue orbs immediately, but dodge red hazard orbs!", "चमकते नीले गोलों पर टैप करें, लाल गोलों से बचें।", "Hit & Dodge", "मारो व बचो"),
        GameDefinition(48, SPEED, "Rapid Sorting", "तीव्र छँटाई", "Swipe or tap Left/Right to sort incoming items into their matching category bin.", "आने वाली वस्तुओं को सही श्रेणी के बिन में जल्दी भेजें।", "Fast Bins", "श्रेणी छँटाई"),
        GameDefinition(49, SPEED, "Go No-Go", "गो नो-गो", "TAP on GO (Cyan circle), HOLD STILL on NO-GO (Rose square)!", "GO (नीला वृत्त) पर टैप करें, NO-GO (लाल वर्ग) पर रुकें!", "Impulse", "आवेग नियंत्रण"),
        GameDefinition(50, SPEED, "Speed Switch", "स्पीड स्विच", "Alternating speed lanes flip the active target cue every few seconds.", "हर कुछ सेकंड में सक्रिय नियम बदलता है—उसी के अनुसार टैप करें।", "Fast Shift", "तेज बदलाव"),

        // CATEGORY 6: PATTERN RECOGNITION (51..60)
        GameDefinition(51, PATTERN, "Shape Sequence", "आकार अनुक्रम", "Identify the repeating or growing geometric shape progression.", "ज्यामितीय आकारों की श्रृंखला में अगला आकार चुनें।", "Shape Rule", "आकार क्रम"),
        GameDefinition(52, PATTERN, "Color Sequence", "रंग अनुक्रम", "Track the cyclic color palette rule and select the next tile.", "रंगों के क्रम का नियम पहचानें और अगला रंग चुनें।", "Hue Cycle", "रंग क्रम"),
        GameDefinition(53, PATTERN, "Matrix Patterns", "मैट्रिक्स पैटर्न", "Analyze the 3×3 Raven-style visual matrix and select the missing tile.", "3×3 दृश्य मैट्रिक्स का विश्लेषण करें और लुप्त टाइल चुनें।", "Visual 3×3", "3×3 तर्क"),
        GameDefinition(54, PATTERN, "Shape Missing", "लुप्त आकार", "Find which cutout piece completes the geometric symmetry grid.", "अधूरे पैटर्न को पूरा करने वाला सही टुकड़ा चुनें।", "Fit Piece", "सही टुकड़ा"),
        GameDefinition(55, PATTERN, "Pattern Completion", "पैटर्न पूर्णता", "Toggle grid cells to complete a perfectly symmetrical pattern.", "ग्रिड के खानों को बदलकर पूर्ण सममित पैटर्न बनाएँ।", "Symmetry", "सममिति"),
        GameDefinition(56, PATTERN, "Rule Finder", "नियम खोजक", "Test input-output examples to deduce the hidden transformation function.", "इनपुट-आउटपुट उदाहरणों से छिपा गणितीय नियम पहचानें।", "Black Box", "छिपा नियम"),
        GameDefinition(57, PATTERN, "Symbol Sequence", "प्रतीक अनुक्रम", "Read the abstract symbol series and predict the next glyph.", "प्रतीकों की श्रृंखला का अगला चिह्न चुनें।", "Glyph Chain", "चिह्न क्रम"),
        GameDefinition(58, PATTERN, "Rotation Pattern", "घूर्णन पैटर्न", "Track the step angle of the rotating arrow or polygon to predict the next turn.", "घूमती आकृति के कोण नियम से अगली दिशा चुनें।", "Angle Step", "कोण क्रम"),
        GameDefinition(59, PATTERN, "Visual Analogy", "दृश्य सादृश्य", "A is to B as C is to ? Deduce the visual transformation rule.", "जैसे A से B बना, वैसे ही C से क्या बनेगा? सही विकल्प चुनें।", "A:B :: C:?", "सादृश्य"),
        GameDefinition(60, PATTERN, "Pattern Master", "पैटर्न मास्टर", "Mixed rapid challenges across color, shape, symmetry and rotation rules.", "रंग, आकार, सममिति और घूर्णन की मिश्रित चुनौती।", "Mixed Pro", "मिश्रित"),

        // CATEGORY 7: LANGUAGE & VOCABULARY (61..70)
        GameDefinition(61, LANGUAGE, "Word Search", "शब्द खोज", "Trace and select the hidden words inside the letter matrix.", "अक्षरों की ग्रिड में छिपे सभी शब्द खोजकर चुनें।", "Find Words", "ग्रिड शब्द"),
        GameDefinition(62, LANGUAGE, "Word Scramble", "शब्द पहेली", "Unscramble the shuffled letters into the correct meaningful word.", "उलझे हुए अक्षरों को सही क्रम में जमाकर शब्द बनाएँ।", "Unscramble", "अक्षर जोड़ो"),
        GameDefinition(63, LANGUAGE, "Anagram Challenge", "एनाग्राम चुनौती", "Pick which candidate word is an exact anagram using every letter once.", "दिए गए शब्द के सभी अक्षरों से बनने वाला सही शब्द चुनें।", "Exact Mix", "अक्षर पुनर्गठन"),
        GameDefinition(64, LANGUAGE, "Synonym Match", "पर्यायवाची मिलान", "Select the word closest in meaning to the prompt word.", "दिए गए शब्द का सबसे समान अर्थ वाला शब्द चुनें।", "Same Meaning", "समानार्थी"),
        GameDefinition(65, LANGUAGE, "Antonym Match", "विलोम मिलान", "Select the word with the opposite meaning of the prompt word.", "दिए गए शब्द का विपरीत अर्थ वाला शब्द चुनें।", "Opposite", "विलोम"),
        GameDefinition(66, LANGUAGE, "Missing Letters", "लुप्त अक्षर", "Fill in the missing letters to complete the word from its clue.", "संकेत देखकर लुप्त अक्षर चुनें और शब्द पूरा करें।", "Fill Blank", "अक्षर भरें"),
        GameDefinition(67, LANGUAGE, "Word Association", "शब्द संबंध", "Pick the word most strongly linked to the three clue words.", "तीन संकेतों से सबसे गहरा संबंध रखने वाला शब्द चुनें।", "Concept Link", "संबंध खोज"),
        GameDefinition(68, LANGUAGE, "Spelling Bee", "स्पेलिंग बी", "Spot the single correctly spelled word among subtle look-alike distractors.", "मिलती-जुलती गलत वर्तनी के बीच सही शब्द पहचानें।", "True Spell", "सही वर्तनी"),
        GameDefinition(69, LANGUAGE, "Sentence Builder", "वाक्य निर्माण", "Arrange the shuffled word tiles in order to form a clear, valid sentence.", "शब्द टाइलों को सही क्रम में सजाकर अर्थपूर्ण वाक्य बनाएँ।", "Word Order", "वाक्य क्रम"),
        GameDefinition(70, LANGUAGE, "Vocabulary Master", "शब्दावली मास्टर", "Match rare definitions and idioms accurately across rapid rounds.", "परिभाषा और अर्थ से सही उन्नत शब्द पहचानें।", "Lexicon", "शब्द ज्ञान"),

        // CATEGORY 8: SPATIAL INTELLIGENCE (71..80)
        GameDefinition(71, SPATIAL, "3D Rotation", "3D घूर्णन", "Compare the target isometric shape and find its valid rotated match.", "लक्ष्य आकृति को घुमाने पर कौन सा विकल्प सही मेल खाता है?", "Iso View", "त्रिविम रूप"),
        GameDefinition(72, SPATIAL, "Mirror Image", "दर्पण प्रतिबिंब", "Identify the exact horizontal or vertical reflection of the pattern.", "दी गई आकृति का सही दर्पण प्रतिबिंब चुनें।", "Reflect", "प्रतिबिंब"),
        GameDefinition(73, SPATIAL, "Cube Counting", "घन गिनती", "Count the total number of stacked 3D cubes including hidden supports.", "छिपे हुए घनों सहित कुल घनों की सही संख्या गिनें।", "3D Stack", "घन संख्या"),
        GameDefinition(74, SPATIAL, "Shape Rotation", "आकृति घूर्णन", "Rotate the tile mentally by 90°, 180°, or 270° and pick the result.", "आकृति को दिए गए कोण पर घुमाकर सही उत्तर चुनें।", "Turn Tile", "कोण घुमाव"),
        GameDefinition(75, SPATIAL, "Spatial Matching", "स्थानिक मिलान", "Pick the silhouette tile matching the exact rotated polygon contour.", "सही घूमती आकृति की रूपरेखा (सिल्हूट) चुनें।", "Silhouette", "रूपरेखा"),
        GameDefinition(76, SPATIAL, "Mental Folding", "मानसिक तह", "A sheet of paper is folded and punched—choose where the holes appear unfolded.", "मुड़े कागज में छेद खोलने पर कहाँ दिखेंगे? सही विकल्प चुनें।", "Paper Fold", "कागज तह"),
        GameDefinition(77, SPATIAL, "Maze Escape", "भूलभुलैया निकास", "Navigate the generated labyrinth from Start to the glowing Exit crystal.", "प्रारंभ बिंदु से चमकते निकास बिंदु तक रास्ता खोजें।", "Labyrinth", "रास्ता खोज", timed = true),
        GameDefinition(78, SPATIAL, "Direction Sense", "दिशा बोध", "Follow turns (Left/Right/North/East) mentally and determine your final direction.", "निर्देशों का अनुसरण करें और अपनी अंतिम दिशा या स्थिति बताएं।", "Compass", "दिशा ज्ञान"),
        GameDefinition(79, SPATIAL, "Block Assembly", "ब्लॉक संयोजन", "Select the pair of polyomino blocks that perfectly fills the target frame.", "लक्ष्य खाँचे को ठीक पूरा करने वाला ब्लॉक टुकड़ा चुनें।", "Fit Frame", "ब्लॉक जोड़ें"),
        GameDefinition(80, SPATIAL, "Spatial Challenge", "स्थानिक चुनौती", "A rapid spatial test mixing mirror, rotation, compass, and block logic.", "दर्पण, घूर्णन, दिशा और ब्लॉक की मिश्रित स्थानिक परीक्षा।", "3D Mix", "मिश्रित 3D"),

        // CATEGORY 9: MULTITASKING & WORKING MEMORY (81..90)
        GameDefinition(81, MULTITASK, "Dual N-Back", "ड्यूअल एन-बैक", "Match BOTH grid position AND letter shown N steps ago simultaneously!", "N चरण पहले की स्थिति और अक्षर दोनों का मिलान करें।", "Pos + Letter", "स्थिति+अक्षर"),
        GameDefinition(82, MULTITASK, "Number & Color", "संख्या और रंग", "Track whether the current card matches the rule for its digit AND its hue.", "कार्ड के अंक और रंग दोनों के नियमों की एक साथ जाँच करें।", "Dual Rule", "दोहरा नियम"),
        GameDefinition(83, MULTITASK, "Listen & Tap", "सुनो और टैप करो", "Match the played pitch height (Low/Mid/High) while answering quick icons!", "स्वर की ऊँचाई पहचानें और दृश्य प्रतीक भी संभालें।", "Audio + Tap", "ध्वनि+टैप", usesAudio = true),
        GameDefinition(84, MULTITASK, "Track Multiple Objects", "बहु-वस्तु ट्रैकिंग", "Memorize the glowing orbs as they bounce and swap—then tap all originals!", "चलते गोलों में चमकते हुए मूल गोलों को ट्रैक करके अंत में चुनें।", "MOT Tracking", "चलते लक्ष्य"),
        GameDefinition(85, MULTITASK, "Dual Task Challenge", "दोहरा कार्य चुनौती", "Solve quick math while keeping a flashing target bar from overflowing!", "गणित हल करें और साथ ही सक्रिय बार को टैप करके नियंत्रित रखें।", "Math + Bar", "गणित+नियंत्रण"),
        GameDefinition(86, MULTITASK, "Sequence & Math", "अनुक्रम और गणित", "Memorize a hidden symbol code, solve 2 quick sums, then recall the code!", "कोड याद रखें, बीच में गणित हल करें, फिर कोड वापस दर्ज करें।", "Hold & Solve", "रोको व हल"),
        GameDefinition(87, MULTITASK, "Visual Audio Match", "दृश्य ध्वनि मिलान", "Decide if the pitch tone height matches the vertical dot position shown.", "क्या ध्वनि का स्वर और बिंदु की ऊँचाई मेल खाते हैं?", "Sync Check", "स्वर मिलान", usesAudio = true),
        GameDefinition(88, MULTITASK, "Task Switch", "कार्य परिवर्तन", "Top lane asks Odd/Even, bottom lane asks Small/Big—respond to the lit lane!", "ऊपर सम/विषम और नीचे छोटा/बड़ा नियम—जगमगाते लेन का उत्तर दें।", "Dual Lane", "दोहरा लेन"),
        GameDefinition(89, MULTITASK, "Memory Under Pressure", "दबाव में स्मृति", "Recall the shown digits before the countdown drains while distractors pop.", "समय समाप्त होने और विकर्षण के बीच दिखाए गए अंक याद रखें।", "Timed Recall", "दबाव स्मृति"),
        GameDefinition(90, MULTITASK, "Multitask Master", "मल्टीटास्क मास्टर", "Switch rapidly across math, color matching, direction and recall cards.", "गणित, रंग, दिशा और स्मृति कार्डों के बीच तेजी से बदलें।", "Split Brain", "बहु-कौशल"),

        // CATEGORY 10: STRATEGY & PROBLEM SOLVING (91..100)
        GameDefinition(91, STRATEGY, "Chess Puzzles", "शतरंज पहेली", "Find the winning single tactical move (checkmate or fork) on the board!", "शतरंज की बिसात पर सही विजेता चाल (चेकमेट या अटैक) चुनें।", "Mate in 1", "विजेता चाल"),
        GameDefinition(92, STRATEGY, "Checkers Tactics", "चेकर्स रणनीति", "Pick the optimal capture jump sequence to dominate the checkers board.", "अधिकतम गोटियाँ पकड़ने वाली सही छलांग चाल चुनें।", "Best Jump", "सही छलांग"),
        GameDefinition(93, STRATEGY, "Tower Builder", "टावर बिल्डर", "Stack moving blocks precisely at center to build the tallest stable tower.", "सही समय पर टैप करके सबसे ऊँचा और स्थिर टावर बनाएँ।", "Precision", "सटीक ढेर"),
        GameDefinition(94, STRATEGY, "Path Finder", "पथ खोजक", "Find the minimum-cost weighted route from Start to Target on the grid.", "कम से कम लागत वाला सबसे अच्छा रास्ता चुनकर लक्ष्य तक पहुँचें।", "Min Cost", "न्यूनतम पथ"),
        GameDefinition(95, STRATEGY, "Resource Manager", "संसाधन प्रबंधक", "Balance Energy, Coin & Research turns to hit the goal before turns end.", "ऊर्जा, सिक्के और शोध संतुलित करके लक्ष्य प्राप्त करें।", "Turn Plan", "रणनीति योजना"),
        GameDefinition(96, STRATEGY, "Move Optimizer", "चाल अनुकूलक", "Light up the entire board in the fewest taps (Lights Out puzzle)!", "कम से कम टैप में पूरा बोर्ड एक समान चमकाएँ।", "Lights Out", "कम चालें"),
        GameDefinition(97, STRATEGY, "Traffic Escape", "ट्रैफ़िक निकास", "Slide blocking vehicles horizontally or vertically to free the cyan hero car!", "अवरोधक वाहन खिसकाकर मुख्य कार को निकास तक बाहर निकालें।", "Rush Slide", "वाहन पहेली", timed = false),
        GameDefinition(98, STRATEGY, "Matchstick Puzzle", "माचिस पहेली", "Move one matchstick mentally to turn a false equation into a true equation!", "एक तीली बदलकर गलत समीकरण को सही बनाएं।", "1-Stick Fix", "एक तीली चाल"),
        GameDefinition(99, STRATEGY, "Strategic Sequence", "रणनीतिक अनुक्रम", "Win the subtraction game (Nim): take 1–3 stones so you force the last stone!", "1–3 पत्थर उठाकर ऐसी चाल चलें जिससे आखिरी पत्थर आप लें।", "Nim Game", "निम रणनीति", timed = false),
        GameDefinition(100, STRATEGY, "Master Planner", "मास्टर प्लानर", "Order dependent tasks with prerequisites and time slots for maximum score.", "निर्भर कार्यों को सही क्रम में व्यवस्थित करके योजना पूरी करें।", "Task Graph", "योजना क्रम"),
    )

    private val byId = allGames.associateBy { it.id }

    fun getById(id: Int): GameDefinition = byId[id] ?: allGames.first()

    fun getByCategory(category: GameCategory): List<GameDefinition> =
        allGames.filter { it.category == category }
}
