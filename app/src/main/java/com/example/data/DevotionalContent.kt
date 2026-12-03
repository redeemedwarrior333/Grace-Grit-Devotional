package com.example.data

import com.example.model.DevotionalReflection
import com.example.model.DevotionalSeries
import java.util.Calendar

object DevotionalContent {

    val series: List<DevotionalSeries> = listOf(
        DevotionalSeries(
            id = "morning_stillness",
            title = "Morning Stillness",
            subtitle = "7-Day Daily Reflections",
            description = "Gentle morning meditations to anchor your heart in peace before the day unfolds.",
            badge = "Daily Free",
            premiumOnly = false
        ),
        DevotionalSeries(
            id = "rooted_in_grace",
            title = "Rooted in Grace",
            subtitle = "5 Days in the Psalms",
            description = "Find deep steadiness when life feels hurried or uncertain through timeless songs of trust.",
            badge = "Sanctuary+",
            premiumOnly = true
        ),
        DevotionalSeries(
            id = "courage_waiting",
            title = "Courage for the Waiting",
            subtitle = "5-Day Quiet Strength Study",
            description = "Encouragement for seasons of unanswered prayer, quiet endurance, and fresh hope.",
            badge = "Sanctuary+",
            premiumOnly = true
        ),
        DevotionalSeries(
            id = "daughters_promise",
            title = "Daughters of Promise",
            subtitle = "4-Day Identity Series",
            description = "Remember who you are in Christ—loved, equipped, and purposefully woven into His story.",
            badge = "Sanctuary+",
            premiumOnly = true
        )
    )

    val reflections: List<DevotionalReflection> = listOf(
        // FREE SERIES: Morning Stillness (7 Days)
        DevotionalReflection(
            id = "ms_day_1",
            seriesId = "morning_stillness",
            dayNumber = 1,
            title = "Before the Noise Begins",
            scriptureRef = "Psalm 46:10 (KJV)",
            verseText = "Be still, and know that I am God: I will be exalted among the heathen, I will be exalted in the earth.",
            reflectionBody = "Before messages, errands, and responsibilities call your name, God invites you into unhurried stillness. Stillness is not emptiness; it is releasing the illusion that everything depends on your frantic striving. When you pause to acknowledge who He is, anxiety loosens its grip and clarity returns to your spirit.",
            practicalStep = "Take three slow breaths before opening your calendar today. Whisper a one-sentence prayer placing your top worry into God's care.",
            closingPrayer = "Father, quiet the hurry in my soul this morning. Help me walk through today anchored in Your steady presence rather than my own urgency. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_2",
            seriesId = "morning_stillness",
            dayNumber = 2,
            title = "Clothed in Quiet Strength",
            scriptureRef = "Proverbs 31:25 (KJV)",
            verseText = "Strength and honour are her clothing; and she shall rejoice in time to come.",
            reflectionBody = "Biblical strength for a woman is rarely loud or performative. It looks like dignity under pressure, kindness when patience runs thin, and hopeful laughter even when tomorrow is still unseen. You do not manufacture this strength alone—you put it on daily as you abide in Christ.",
            practicalStep = "Notice one moment today where you feel stretched thin, and choose a gentle, unhurried response instead of tension.",
            closingPrayer = "Lord, clothe me today in Your strength and grace. Teach me to face what lies ahead with peace and quiet confidence. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_3",
            seriesId = "morning_stillness",
            dayNumber = 3,
            title = "Mercies Fresh at Dawn",
            scriptureRef = "Lamentations 3:22-23 (KJV)",
            verseText = "It is of the Lord's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness.",
            reflectionBody = "Yesterday's mistakes, tired words, or unfinished tasks do not get to define today. Scripture promises that God's compassion arrives with every sunrise—not recycled, not rationed, and never reluctant. You begin this morning with a clean slate held by faithful hands.",
            practicalStep = "Write down one regret from this week and consciously leave it behind, thanking God for a fresh beginning right now.",
            closingPrayer = "Faithful God, thank You for mercies that greet me anew today. Help me extend that same grace to myself and to the people I meet. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_4",
            seriesId = "morning_stillness",
            dayNumber = 4,
            title = "Light for One Step",
            scriptureRef = "Psalm 119:105 (KJV)",
            verseText = "Thy word is a lamp unto my feet, and a light unto my path.",
            reflectionBody = "A lantern in ancient times never illuminated miles down the road—it lit only the next couple of paces so a traveler wouldn't stumble in the dark. If you cannot see the whole five-year picture right now, take heart. God gives wisdom for the step directly in front of you.",
            practicalStep = "Identify the single next faithful action you need to take today, and trust God with the outcomes you cannot yet see.",
            closingPrayer = "Lord, forgive me when I demand the whole map instead of trusting Your hand. Shine Your light on my next step today. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_5",
            seriesId = "morning_stillness",
            dayNumber = 5,
            title = "The Gift of a Gentle Spirit",
            scriptureRef = "Philippians 4:5-6 (KJV)",
            verseText = "Let your moderation be known unto all men. The Lord is at hand. Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.",
            reflectionBody = "Gentleness is strength under the guidance of love. When we remember that the Lord is near—right beside us in traffic, kitchens, clinics, and offices—we can trade anxious control for prayerful gratitude.",
            practicalStep = "Turn one recurring worry into a written prayer in your journal today, pairing it with one specific thing you are thankful for.",
            closingPrayer = "Jesus, You are near to me right now. Trade my anxious thoughts for Your peace that guards my heart and mind. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_6",
            seriesId = "morning_stillness",
            dayNumber = 6,
            title = "Held When You Feel Unseen",
            scriptureRef = "Genesis 16:13 (KJV)",
            verseText = "And she called the name of the Lord that spake unto her, Thou God seest me.",
            reflectionBody = "Hagar, exhausted in the wilderness, was the first person in Scripture to give God a name: El Roi, the God who sees. Much of a woman's faithfulness happens in quiet, unseen spaces—caring for others, praying silently, holding households together. Nothing you carry escapes His tender notice.",
            practicalStep = "Send a short encouraging message to another woman whose quiet faithfulness often goes unnoticed.",
            closingPrayer = "God who sees me, thank You that I am never invisible to You. Refresh my weary places with Your presence today. Amen.",
            premiumOnly = false
        ),
        DevotionalReflection(
            id = "ms_day_7",
            seriesId = "morning_stillness",
            dayNumber = 7,
            title = "Sabbath for the Soul",
            scriptureRef = "Matthew 11:28 (KJV)",
            verseText = "Come unto me, all ye that labour and are heavy laden, and I will give you rest.",
            reflectionBody = "Jesus does not wait until you finish your to-do list to welcome you. He invites tired hearts to come as they are. True rest is not laziness; it is an act of worship declaring that God sustains the world while we breathe.",
            practicalStep = "Carve out 20 screen-free minutes today simply to rest, read Scripture, or walk outdoors in gratitude.",
            closingPrayer = "Lord Jesus, I bring my heavy burdens to You. Teach my soul the rhythm of Your unforced grace. Amen.",
            premiumOnly = false
        ),

        // PREMIUM SERIES 1: Rooted in Grace
        DevotionalReflection(
            id = "rg_day_1",
            seriesId = "rooted_in_grace",
            dayNumber = 1,
            title = "Planted by Living Streams",
            scriptureRef = "Psalm 1:3 (KJV)",
            verseText = "And he shall be like a tree planted by the rivers of water, that bringeth forth his fruit in his season; his leaf also shall not wither.",
            reflectionBody = "Fruitfulness never comes from straining; it grows naturally when roots drink deeply from living water. Even in dry cultural or personal seasons, a woman rooted in Scripture remains nourished from within, bearing patience, joy, and compassion right on time.",
            practicalStep = "Choose one short Psalm to read slowly morning and evening for the next five days.",
            closingPrayer = "Lord, sink my roots deep into Your Word so my heart stays green and steady in every season. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "rg_day_2",
            seriesId = "rooted_in_grace",
            dayNumber = 2,
            title = "Shepherd of Quiet Waters",
            scriptureRef = "Psalm 23:2-3 (KJV)",
            verseText = "He maketh me to lie down in green pastures: he leadeth me beside the still waters. He restoreth my soul.",
            reflectionBody = "Sheep will not lie down if they are afraid or agitated. Our Good Shepherd creates safety around us before asking anything from us. Soul restoration is His specialty—mending fragmented attention and worn-out emotions with unhurried care.",
            practicalStep = "Pause at midday to pray Psalm 23 slowly, inserting your own name into each promise.",
            closingPrayer = "Good Shepherd, restore the worn corners of my soul and lead me beside Your quiet waters today. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "rg_day_3",
            seriesId = "rooted_in_grace",
            dayNumber = 3,
            title = "Honest Lament, Steadfast Trust",
            scriptureRef = "Psalm 62:8 (KJV)",
            verseText = "Trust in him at all times; ye people, pour out your heart before him: God is a refuge for us.",
            reflectionBody = "Biblical faith never asks you to pretend everything is fine. Pouring out your unfiltered grief, confusion, or fatigue before God is itself an act of deep trust. A refuge is meant to be run into during storms, not admired from afar.",
            practicalStep = "Journal an unfiltered, completely honest prayer today without trying to polish your words.",
            closingPrayer = "God my refuge, thank You that You welcome my tears as warmly as my songs. Hold my heart steady in You. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "rg_day_4",
            seriesId = "rooted_in_grace",
            dayNumber = 4,
            title = "Lift Your Eyes to the Hills",
            scriptureRef = "Psalm 121:1-2 (KJV)",
            verseText = "I will lift up mine eyes unto the hills, from whence cometh my help. My help cometh from the Lord, which made heaven and earth.",
            reflectionBody = "When problems press close, our gaze shrinks downward. The psalmist intentionally lifts his eyes beyond immediate obstacles to the Maker of mountains and stars. The Creator of galaxies is personally attentive to your steps.",
            practicalStep = "Step outside or look through a window at the sky and thank God for three aspects of His creation.",
            closingPrayer = "Maker of heaven and earth, lift my eyes from worry to Your faithfulness today. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "rg_day_5",
            seriesId = "rooted_in_grace",
            dayNumber = 5,
            title = "Songs in the Night",
            scriptureRef = "Psalm 42:8 (KJV)",
            verseText = "Yet the Lord will command his lovingkindness in the day time, and in the night his song shall be with me.",
            reflectionBody = "Praise does not wait until circumstances resolve. In the middle of unanswered questions, God gives melodies of comfort that remind us night is temporary and morning is assured.",
            practicalStep = "Listen to or sing one worship hymn as you wind down tonight.",
            closingPrayer = "Lord, place Your song of steadfast love within my heart tonight and always. Amen.",
            premiumOnly = true
        ),

        // PREMIUM SERIES 2: Courage for the Waiting
        DevotionalReflection(
            id = "cw_day_1",
            seriesId = "courage_waiting",
            dayNumber = 1,
            title = "Renewed Wings in the Wait",
            scriptureRef = "Isaiah 40:31 (KJV)",
            verseText = "But they that wait upon the Lord shall renew their strength; they shall mount up with wings as eagles.",
            reflectionBody = "Waiting in Scripture is never passive resignation—it is active expectation woven into God's faithfulness like strands of rope. Every season of delay can quietly strengthen spiritual resilience you will rely on later.",
            practicalStep = "Write down one area where you are waiting on God, and pray for grace to trust His timing.",
            closingPrayer = "Lord, renew my strength in this waiting season and keep my heart tender toward You. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "cw_day_2",
            seriesId = "courage_waiting",
            dayNumber = 2,
            title = "Goodness in the Land of the Living",
            scriptureRef = "Psalm 27:13-14 (KJV)",
            verseText = "I had fainted, unless I had believed to see the goodness of the Lord in the land of the living. Wait on the Lord: be of good courage.",
            reflectionBody = "David reminds his own weary heart that God's goodness is not reserved only for eternity—it breaks through right here in ordinary life. Courage grows when we refuse to let delay erase hope.",
            practicalStep = "Spot one small evidence of God's goodness in your life today and record it under Gratitude.",
            closingPrayer = "Father, keep my heart brave and expectant to see Your goodness right here today. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "cw_day_3",
            seriesId = "courage_waiting",
            dayNumber = 3,
            title = "Purposeful Hidden Years",
            scriptureRef = "Psalm 37:5 (KJV)",
            verseText = "Commit thy way unto the Lord; trust also in him; and he shall bring it to pass.",
            reflectionBody = "Seeds spend weeks underground in dark soil before any green shoot appears. Hidden seasons are never wasted in God's economy; He forms character in quiet places that public platforms could never produce.",
            practicalStep = "Serve someone quietly today without seeking credit or recognition.",
            closingPrayer = "Lord, I roll my plans onto Your shoulders. Form Your character in me while I wait. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "cw_day_4",
            seriesId = "courage_waiting",
            dayNumber = 4,
            title = "Peace Beyond Understanding",
            scriptureRef = "Isaiah 26:3 (KJV)",
            verseText = "Thou wilt keep him in perfect peace, whose mind is stayed on thee: because he trusteth in thee.",
            reflectionBody = "Double peace—shalom shalom—is promised to the mind that leans into God. When circular thoughts spin around 'what if,' gently redirect your focus to 'who God is.'",
            practicalStep = "Whenever an anxious 'what if' surfaces today, answer it aloud with a truth about God's character.",
            closingPrayer = "Prince of Peace, anchor my wandering thoughts in Your unchanging faithfulness. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "cw_day_5",
            seriesId = "courage_waiting",
            dayNumber = 5,
            title = "Joy That Outlasts Tears",
            scriptureRef = "Psalm 30:5 (KJV)",
            verseText = "Weeping may endure for a night, but joy cometh in the morning.",
            reflectionBody = "Sorrow is a guest for a night, not a permanent resident. Dawn always answers darkness because God's faithfulness outlasts every storm.",
            practicalStep = "Pray for a sister in the Community Prayer Board who is walking through a hard night.",
            closingPrayer = "God of the morning, bring comfort to every grieving heart and awaken fresh joy in us. Amen.",
            premiumOnly = true
        ),

        // PREMIUM SERIES 3: Daughters of Promise
        DevotionalReflection(
            id = "dp_day_1",
            seriesId = "daughters_promise",
            dayNumber = 1,
            title = "Fearfully and Wonderfully Woven",
            scriptureRef = "Psalm 139:14 (KJV)",
            verseText = "I will praise thee; for I am fearfully and wonderfully made: marvellous are thy works.",
            reflectionBody = "You are not an afterthought or an assembly of flaws to be fixed. Your temperament, tenderness, intellect, and story were crafted with deliberate artistry by a loving Creator.",
            practicalStep = "Replace one self-critical thought today with gratitude for how God designed you.",
            closingPrayer = "Creator God, teach me to see myself through Your eyes of delight and purpose. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "dp_day_2",
            seriesId = "daughters_promise",
            dayNumber = 2,
            title = "Called His Workmanship",
            scriptureRef = "Ephesians 2:10 (KJV)",
            verseText = "For we are his workmanship, created in Christ Jesus unto good works, which God hath before ordained that we should walk in them.",
            reflectionBody = "The word 'workmanship' means masterpiece or poem. Your calling does not require copying another woman's gifts—God prepared good works uniquely shaped for your hands and season.",
            practicalStep = "Ask God to show you one person within reach today whom you can bless with your natural gifts.",
            closingPrayer = "Lord, thank You for shaping my life with intention. Lead me into the good works You prepared for me. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "dp_day_3",
            seriesId = "daughters_promise",
            dayNumber = 3,
            title = "Adopted and Beloved",
            scriptureRef = "1 John 3:1 (KJV)",
            verseText = "Behold, what manner of love the Father hath bestowed upon us, that we should be called the sons of God.",
            reflectionBody = "You live from acceptance, not for acceptance. Because you are a beloved daughter of the King, you no longer have to exhaust yourself earning approval from the crowd.",
            practicalStep = "Speak this truth before your day begins: 'I am deeply loved in Christ before I accomplish a single task.'",
            closingPrayer = "Abba Father, root my identity securely in Your unconditional love today. Amen.",
            premiumOnly = true
        ),
        DevotionalReflection(
            id = "dp_day_4",
            seriesId = "daughters_promise",
            dayNumber = 4,
            title = "For Such a Time as This",
            scriptureRef = "Esther 4:14 (KJV)",
            verseText = "And who knoweth whether thou art come to the kingdom for such a time as this?",
            reflectionBody = "God placed you in your exact neighborhood, family, workplace, and generation on purpose. Small acts of courage and compassion ripple further than we ever see.",
            practicalStep = "Take one courageous, loving step today that you have been postponing out of fear.",
            closingPrayer = "Lord, give me Esther's clarity and courage to love boldly right where You have placed me. Amen.",
            premiumOnly = true
        )
    )

    fun reflectionOfTheDay(): DevotionalReflection {
        val freeDays = reflections.filter { !it.premiumOnly }
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return freeDays[dayOfYear % freeDays.size]
    }
}
