package com.example.data.quran

import com.example.data.model.AyahItem
import com.example.data.model.QuranTranslation

/**
 * Authentic pre-bundled complete Surahs with Arabic text, transliteration,
 * and three switchable translations for instant offline reading.
 */
object BundledQuranData {
    val surahs: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(
                1,
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "Bismillahir-Rahmanir-Rahim",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                    QuranTranslation.ENGLISH_YUSUF to "In the name of Allah, Most Gracious, Most Merciful.",
                    QuranTranslation.FRENCH to "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux.",
                ),
            ),
            AyahItem(
                2,
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "Al-hamdu lillahi Rabbil-'alamin",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "[All] praise is [due] to Allah, Lord of the worlds.",
                    QuranTranslation.ENGLISH_YUSUF to "Praise be to Allah, the Cherisher and Sustainer of the worlds.",
                    QuranTranslation.FRENCH to "Louange à Allah, Seigneur de l'univers.",
                ),
            ),
            AyahItem(
                3,
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "Ar-Rahmanir-Rahim",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "The Entirely Merciful, the Especially Merciful,",
                    QuranTranslation.ENGLISH_YUSUF to "Most Gracious, Most Merciful;",
                    QuranTranslation.FRENCH to "Le Tout Miséricordieux, le Très Miséricordieux,",
                ),
            ),
            AyahItem(
                4,
                "مَالِكِ يَوْمِ الدِّينِ",
                "Maliki yawmid-din",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "Sovereign of the Day of Recompense.",
                    QuranTranslation.ENGLISH_YUSUF to "Master of the Day of Judgment.",
                    QuranTranslation.FRENCH to "Maître du Jour de la rétribution.",
                ),
            ),
            AyahItem(
                5,
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "Iyyaka na'budu wa iyyaka nasta'in",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "It is You we worship and You we ask for help.",
                    QuranTranslation.ENGLISH_YUSUF to "Thee do we worship, and Thine aid we seek.",
                    QuranTranslation.FRENCH to "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours.",
                ),
            ),
            AyahItem(
                6,
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Ihdinas-siratal-mustaqim",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "Guide us to the straight path —",
                    QuranTranslation.ENGLISH_YUSUF to "Show us the straight way,",
                    QuranTranslation.FRENCH to "Guide-nous dans le droit chemin,",
                ),
            ),
            AyahItem(
                7,
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                "Siratal-ladhina an'amta 'alayhim ghayril-maghdubi 'alayhim wa lad-dallin",
                mapOf(
                    QuranTranslation.ENGLISH_SAHIH to "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.",
                    QuranTranslation.ENGLISH_YUSUF to "The way of those on whom Thou hast bestowed Thy Grace, those whose (portion) is not wrath, and who go not astray.",
                    QuranTranslation.FRENCH to "le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.",
                ),
            ),
        ),
        93 to listOf(
            AyahItem(1, "وَالضُّحَىٰ", "Wad-duha", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "By the morning brightness",
                QuranTranslation.ENGLISH_YUSUF to "By the Glorious Morning Light,",
                QuranTranslation.FRENCH to "Par le Jour Montant !",
            )),
            AyahItem(2, "وَاللَّيْلِ إِذَا سَجَىٰ", "Wal-layli idha saja", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And [by] the night when it covers with darkness,",
                QuranTranslation.ENGLISH_YUSUF to "And by the Night when it is still,",
                QuranTranslation.FRENCH to "Et par la nuit quand elle couvre tout !",
            )),
            AyahItem(3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Ma wadda'aka Rabbuka wa ma qala", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Your Lord has not taken leave of you, nor has He detested [you].",
                QuranTranslation.ENGLISH_YUSUF to "Thy Guardian-Lord hath not forsaken thee, nor is He displeased.",
                QuranTranslation.FRENCH to "Ton Seigneur ne t'a ni abandonné, ni détesté.",
            )),
            AyahItem(4, "وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ", "Wa lal-akhiratu khayrun laka minal-ula", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And the Hereafter is better for you than the first [life].",
                QuranTranslation.ENGLISH_YUSUF to "And verily the Hereafter will be better for thee than the present.",
                QuranTranslation.FRENCH to "La vie dernière t'est, certes, meilleure que la vie présente.",
            )),
            AyahItem(5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "Wa la-sawfa yu'tika Rabbuka fatarda", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And your Lord is going to give you, and you will be satisfied.",
                QuranTranslation.ENGLISH_YUSUF to "And soon will thy Guardian-Lord give thee (that wherewith) thou shalt be well-pleased.",
                QuranTranslation.FRENCH to "Ton Seigneur t'accordera certes [Ses faveurs], et alors tu seras satisfait.",
            )),
            AyahItem(6, "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ", "Alam yajidka yatiman fa-awa", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Did He not find you an orphan and give [you] refuge?",
                QuranTranslation.ENGLISH_YUSUF to "Did He not find thee an orphan and give thee shelter?",
                QuranTranslation.FRENCH to "Ne t'a-t-Il pas trouvé orphelin ? Alors Il t'a accueilli !",
            )),
            AyahItem(7, "وَوَجَدَكَ ضَالًّا فَهَدَىٰ", "Wa wajadaka dallan fahada", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And He found you lost and guided [you],",
                QuranTranslation.ENGLISH_YUSUF to "And He found thee wandering, and He gave thee guidance.",
                QuranTranslation.FRENCH to "Ne t'a-t-Il pas trouvé égaré ? Alors Il t'a guidé.",
            )),
            AyahItem(8, "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ", "Wa wajadaka 'a'ilan fa-aghna", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And He found you poor and made [you] self-sufficient.",
                QuranTranslation.ENGLISH_YUSUF to "And He found thee in need, and made thee independent.",
                QuranTranslation.FRENCH to "Ne t'a-t-Il pas trouvé pauvre ? Alors Il t'a enrichi.",
            )),
            AyahItem(9, "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ", "Fa-ammal-yatima fala taqhar", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "So as for the orphan, do not oppress [him].",
                QuranTranslation.ENGLISH_YUSUF to "Therefore, treat not the orphan with harshness,",
                QuranTranslation.FRENCH to "Quant à l'orphelin, donc, ne le maltraite pas.",
            )),
            AyahItem(10, "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ", "Wa ammas-sa'ila fala tanhar", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And as for the petitioner, do not repel [him].",
                QuranTranslation.ENGLISH_YUSUF to "Nor repulse the petitioner;",
                QuranTranslation.FRENCH to "Quant au demandeur, ne le repousse pas.",
            )),
            AyahItem(11, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "Wa amma bi-ni'mati Rabbika fahaddith", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "But as for the favor of your Lord, report [it].",
                QuranTranslation.ENGLISH_YUSUF to "But the bounty of the Lord — rehearse and proclaim!",
                QuranTranslation.FRENCH to "Et quant au bienfait de ton Seigneur, proclame-le.",
            )),
        ),
        94 to listOf(
            AyahItem(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Alam nashrah laka sadrak", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Did We not expand for you your breast?",
                QuranTranslation.ENGLISH_YUSUF to "Have We not expanded thee thy breast?",
                QuranTranslation.FRENCH to "N'avons-Nous pas ouvert pour toi ta poitrine ?",
            )),
            AyahItem(2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "Wa wada'na 'anka wizrak", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And We removed from you your burden",
                QuranTranslation.ENGLISH_YUSUF to "And removed from thee thy burden,",
                QuranTranslation.FRENCH to "Et ne t'avons-Nous pas déchargé du fardeau",
            )),
            AyahItem(3, "الَّذِي أَنقَضَ ظَهْرَكَ", "Alladhi anqada zahrak", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Which had weighed upon your back",
                QuranTranslation.ENGLISH_YUSUF to "The which did gall thy back?",
                QuranTranslation.FRENCH to "qui accablait ton dos ?",
            )),
            AyahItem(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Wa rafa'na laka dhikrak", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And raised high for you your repute.",
                QuranTranslation.ENGLISH_YUSUF to "And raised high the esteem (in which) thou (art held)?",
                QuranTranslation.FRENCH to "Et exalté pour toi ta renommée ?",
            )),
            AyahItem(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fa-inna ma'al-'usri yusra", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "For indeed, with hardship [will be] ease.",
                QuranTranslation.ENGLISH_YUSUF to "So, verily, with every difficulty, there is relief:",
                QuranTranslation.FRENCH to "A côté de la difficulté est, certes, une facilité !",
            )),
            AyahItem(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Inna ma'al-'usri yusra", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Indeed, with hardship [will be] ease.",
                QuranTranslation.ENGLISH_YUSUF to "Verily, with every difficulty there is relief.",
                QuranTranslation.FRENCH to "A côté de la difficulté est, certes, une facilité !",
            )),
            AyahItem(7, "فَإِذَا فَرَغْتَ فَانصَبْ", "Fa-idha faraghta fansab", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "So when you have finished [your duties], then stand up [for worship].",
                QuranTranslation.ENGLISH_YUSUF to "Therefore, when thou art free, still labour hard,",
                QuranTranslation.FRENCH to "Quand tu te libères, donc, lève-toi,",
            )),
            AyahItem(8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "Wa ila Rabbika farghab", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And to your Lord direct [your] longing.",
                QuranTranslation.ENGLISH_YUSUF to "And to thy Lord turn all thy attention.",
                QuranTranslation.FRENCH to "Et à ton Seigneur aspire.",
            )),
        ),
        97 to listOf(
            AyahItem(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Inna anzalnahu fi laylatil-qadr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Indeed, We sent the Qur'an down during the Night of Decree.",
                QuranTranslation.ENGLISH_YUSUF to "We have indeed revealed this (Message) in the Night of Power.",
                QuranTranslation.FRENCH to "Nous l'avons certes fait descendre pendant la nuit d'Al-Qadr.",
            )),
            AyahItem(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "Wa ma adraka ma laylatul-qadr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And what can make you know what is the Night of Decree?",
                QuranTranslation.ENGLISH_YUSUF to "And what will explain to thee what the Night of Power is?",
                QuranTranslation.FRENCH to "Et qui te dira ce qu'est la nuit d'Al-Qadr ?",
            )),
            AyahItem(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "Laylatul-qadri khayrun min alfi shahr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "The Night of Decree is better than a thousand months.",
                QuranTranslation.ENGLISH_YUSUF to "The Night of Power is better than a thousand months.",
                QuranTranslation.FRENCH to "La nuit d'Al-Qadr est meilleure que mille mois.",
            )),
            AyahItem(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "Tanazzalul-mala'ikatu war-ruhu fiha bi-idhni Rabbihim min kulli amr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "The angels and the Spirit descend therein by permission of their Lord for every matter.",
                QuranTranslation.ENGLISH_YUSUF to "Therein come down the angels and the Spirit by Allah's permission, on every errand.",
                QuranTranslation.FRENCH to "Durant celle-ci descendent les Anges ainsi que l'Esprit, par permission de leur Seigneur pour tout ordre.",
            )),
            AyahItem(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Salamun hiya hatta matla'il-fajr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Peace it is until the emergence of dawn.",
                QuranTranslation.ENGLISH_YUSUF to "Peace! This until the rise of morn!",
                QuranTranslation.FRENCH to "Elle est paix et salut jusqu'à l'apparition de l'aube.",
            )),
        ),
        103 to listOf(
            AyahItem(1, "وَالْعَصْرِ", "Wal-'asr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "By time,",
                QuranTranslation.ENGLISH_YUSUF to "By (the Token of) Time (through the ages),",
                QuranTranslation.FRENCH to "Par le Temps !",
            )),
            AyahItem(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Innal-insana lafi khusr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Indeed, mankind is in loss,",
                QuranTranslation.ENGLISH_YUSUF to "Verily Man is in loss,",
                QuranTranslation.FRENCH to "L'homme est certes en perdition,",
            )),
            AyahItem(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Illal-ladhina amanu wa 'amilus-salihati wa tawasaw bil-haqqi wa tawasaw bis-sabr", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.",
                QuranTranslation.ENGLISH_YUSUF to "Except such as have Faith, and do righteous deeds, and join together in the mutual teaching of Truth, and of Patience and Constancy.",
                QuranTranslation.FRENCH to "sauf ceux qui croient et accomplissent les bonnes œuvres, s'enjoignent mutuellement la vérité et s'enjoignent mutuellement l'endurance.",
            )),
        ),
        108 to listOf(
            AyahItem(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Inna a'taynaka al-kawthar", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Indeed, We have granted you al-Kawthar.",
                QuranTranslation.ENGLISH_YUSUF to "To thee have We granted the Fount (of Abundance).",
                QuranTranslation.FRENCH to "Nous t'avons certes accordé l'Abondance.",
            )),
            AyahItem(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Fasalli li-Rabbika wanhar", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "So pray to your Lord and sacrifice.",
                QuranTranslation.ENGLISH_YUSUF to "Therefore to thy Lord turn in Prayer and Sacrifice.",
                QuranTranslation.FRENCH to "Accomplis la Salat pour ton Seigneur et sacrifie.",
            )),
            AyahItem(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Inna shani'aka huwal-abtar", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Indeed, your enemy is the one cut off.",
                QuranTranslation.ENGLISH_YUSUF to "For he who hateth thee, he will be cut off.",
                QuranTranslation.FRENCH to "Celui qui te hait sera certes sans postérité.",
            )),
        ),
        110 to listOf(
            AyahItem(1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "Idha ja'a nasrullahi wal-fath", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "When the victory of Allah has come and the conquest,",
                QuranTranslation.ENGLISH_YUSUF to "When comes the Help of Allah, and Victory,",
                QuranTranslation.FRENCH to "Lorsque vient le secours d'Allah ainsi que la victoire,",
            )),
            AyahItem(2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "Wa ra'aytan-nasa yadkhuluna fi dinillahi afwaja", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And you see the people entering into the religion of Allah in multitudes,",
                QuranTranslation.ENGLISH_YUSUF to "And thou dost see the people enter Allah's Religion in crowds,",
                QuranTranslation.FRENCH to "et que tu vois les gens entrer en foule dans la religion d'Allah,",
            )),
            AyahItem(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "Fasabbih bihamdi Rabbika wastaghfirh, innahu kana tawwaba", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.",
                QuranTranslation.ENGLISH_YUSUF to "Celebrate the praises of thy Lord, and pray for His Forgiveness: for He is Oft-Returning (in Grace and Mercy).",
                QuranTranslation.FRENCH to "alors, par la louange, célèbre la gloire de ton Seigneur et implore Son pardon. Car c'est Lui le grand Accueillant au repentir.",
            )),
        ),
        112 to listOf(
            AyahItem(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Qul Huwallahu Ahad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Say, \"He is Allah, [who is] One,",
                QuranTranslation.ENGLISH_YUSUF to "Say: He is Allah, the One and Only;",
                QuranTranslation.FRENCH to "Dis : « Il est Allah, Unique.",
            )),
            AyahItem(2, "اللَّهُ الصَّمَدُ", "Allahus-Samad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Allah, the Eternal Refuge.",
                QuranTranslation.ENGLISH_YUSUF to "Allah, the Eternal, Absolute;",
                QuranTranslation.FRENCH to "Allah, Le Seul à être imploré pour ce que nous désirons.",
            )),
            AyahItem(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lam yalid wa lam yulad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "He neither begets nor is born,",
                QuranTranslation.ENGLISH_YUSUF to "He begetteth not, nor is He begotten;",
                QuranTranslation.FRENCH to "Il n'a jamais engendré, n'a pas été engendré non plus.",
            )),
            AyahItem(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Wa lam yakun lahu kufuwan ahad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Nor is there to Him any equivalent.\"",
                QuranTranslation.ENGLISH_YUSUF to "And there is none like unto Him.",
                QuranTranslation.FRENCH to "Et nul n'est égal à Lui. »",
            )),
        ),
        113 to listOf(
            AyahItem(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Qul a'udhu bi-Rabbil-falaq", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Say, \"I seek refuge in the Lord of daybreak",
                QuranTranslation.ENGLISH_YUSUF to "Say: I seek refuge with the Lord of the Dawn,",
                QuranTranslation.FRENCH to "Dis : « Je cherche protection auprès du Seigneur de l'aube naissante,",
            )),
            AyahItem(2, "مِن شَرِّ مَا خَلَقَ", "Min sharri ma khalaq", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "From the evil of that which He created",
                QuranTranslation.ENGLISH_YUSUF to "From the mischief of created things;",
                QuranTranslation.FRENCH to "contre le mal des êtres qu'Il a créés,",
            )),
            AyahItem(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Wa min sharri ghasiqin idha waqab", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And from the evil of darkness when it settles",
                QuranTranslation.ENGLISH_YUSUF to "From the mischief of Darkness as it overspreads;",
                QuranTranslation.FRENCH to "contre le mal de l'obscurité quand elle s'approfondit,",
            )),
            AyahItem(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Wa min sharrin-naffathati fil-'uqad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And from the evil of the blowers in knots",
                QuranTranslation.ENGLISH_YUSUF to "From the mischief of those who practise secret arts;",
                QuranTranslation.FRENCH to "contre le mal de celles qui soufflent sur les nœuds,",
            )),
            AyahItem(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Wa min sharri hasidin idha hasad", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "And from the evil of an envier when he envies.\"",
                QuranTranslation.ENGLISH_YUSUF to "And from the mischief of the envious one as he practises envy.",
                QuranTranslation.FRENCH to "et contre le mal de l'envieux quand il envie. »",
            )),
        ),
        114 to listOf(
            AyahItem(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Qul a'udhu bi-Rabbin-nas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Say, \"I seek refuge in the Lord of mankind,",
                QuranTranslation.ENGLISH_YUSUF to "Say: I seek refuge with the Lord and Cherisher of Mankind,",
                QuranTranslation.FRENCH to "Dis : « Je cherche protection auprès du Seigneur des hommes,",
            )),
            AyahItem(2, "مَلِكِ النَّاسِ", "Malikin-nas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "The Sovereign of mankind,",
                QuranTranslation.ENGLISH_YUSUF to "The King (or Ruler) of Mankind,",
                QuranTranslation.FRENCH to "Le Souverain des hommes,",
            )),
            AyahItem(3, "إِلَٰهِ النَّاسِ", "Ilahin-nas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "The God of mankind,",
                QuranTranslation.ENGLISH_YUSUF to "The God (or Judge) of Mankind,",
                QuranTranslation.FRENCH to "Dieu des hommes,",
            )),
            AyahItem(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min sharril-waswasil-khannas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "From the evil of the retreating whisperer —",
                QuranTranslation.ENGLISH_YUSUF to "From the mischief of the Whisperer (of Evil), who withdraws,",
                QuranTranslation.FRENCH to "contre le mal du mauvais conseiller, furtif,",
            )),
            AyahItem(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Alladhi yuwaswisu fi sudurin-nas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "Who whispers [evil] into the breasts of mankind —",
                QuranTranslation.ENGLISH_YUSUF to "(The same) who whispers into the hearts of Mankind,",
                QuranTranslation.FRENCH to "qui souffle le mal dans les poitrines des hommes,",
            )),
            AyahItem(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-nas", mapOf(
                QuranTranslation.ENGLISH_SAHIH to "From among the jinn and mankind.\"",
                QuranTranslation.ENGLISH_YUSUF to "Among Jinns and among men.",
                QuranTranslation.FRENCH to "qu'il (le conseiller) soit un djinn, ou un être humain. »",
            )),
        ),
    )
}
