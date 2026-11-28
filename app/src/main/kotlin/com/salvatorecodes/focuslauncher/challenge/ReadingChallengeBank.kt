package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

internal data class ReadingPromptTemplate(
    val id: String,
    val difficulty: ChallengeDifficulty,
    val passage: String,
    val question: String,
    val correctOption: String,
    val distractors: List<String>,
)

internal object ReadingChallengeBank {

    val entries: List<ReadingPromptTemplate> = listOf(
        // EASY (10)
        ReadingPromptTemplate(
            id = "read_easy_01",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Sea otters often wrap themselves in kelp before sleeping. The anchored kelp keeps them from drifting away in ocean currents.",
            question = "Why do sea otters wrap themselves in kelp?",
            correctOption = "To avoid drifting away while asleep",
            distractors = listOf(
                "To hide from deep-sea whales",
                "To trap small fish for breakfast",
                "To warm their paws in winter",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_02",
            difficulty = ChallengeDifficulty.EASY,
            passage = "A single honeybee visits roughly fifty to one hundred flowers during one collection flight. It carries nectar back to the hive in a special pouch.",
            question = "How does a honeybee carry nectar back to the hive?",
            correctOption = "In a special pouch",
            distractors = listOf(
                "On the tips of its wings",
                "Inside rolled tree leaves",
                "Between its front legs",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_03",
            difficulty = ChallengeDifficulty.EASY,
            passage = "In the 18th century, ships carried citrus fruit such as lemons on long ocean voyages. Vitamin C in the fruit prevented sailors from developing scurvy.",
            question = "What prevented sailors from getting scurvy?",
            correctOption = "Vitamin C from citrus fruit",
            distractors = listOf(
                "Boiling seawater before drinking",
                "Extra salt added to dried beef",
                "Sleeping on deck in daylight",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_04",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Sound travels more than four times faster through water than through air. Because water molecules sit closer together, vibrations pass from one to the next quickly.",
            question = "Why does sound move faster in water than in air?",
            correctOption = "Water molecules are closer together",
            distractors = listOf(
                "Ocean currents push sound waves forward",
                "Water has no temperature changes",
                "Air absorbs all low-pitched noises",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_05",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Before mechanical clocks became common, town bakers relied on hourglasses filled with fine sand. Turning the glass marked steady intervals for bread to rise and bake.",
            question = "What did bakers use to measure baking intervals?",
            correctOption = "Sand-filled hourglasses",
            distractors = listOf(
                "Brass pocket watches",
                "Pendulum wall clocks",
                "Wax candles with iron pins",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_06",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Giraffes have the same number of neck vertebrae as humans—just seven. Each bone in a giraffe's neck, however, can grow over ten inches long.",
            question = "How many neck vertebrae does a giraffe have?",
            correctOption = "Seven",
            distractors = listOf(
                "Fourteen",
                "Twenty-one",
                "Ten",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_07",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Libraries in ancient Alexandria stored scrolls in labeled pigeonholes instead of standing books on shelves. Each tag hung from the end of a scroll so readers could identify it without unrolling it.",
            question = "Why were tags hung from the ends of scrolls?",
            correctOption = "So readers could identify them without unrolling",
            distractors = listOf(
                "To keep mice away from the papyrus",
                "To weigh down the scrolls in wind",
                "To mark which scrolls were overdue",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_08",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Desert tortoises spend up to ninety-five percent of their lives underground. Their burrows stay cool during scorching afternoons and hold warmth through cold desert nights.",
            question = "How do burrows help desert tortoises survive?",
            correctOption = "They stay cool by day and warm by night",
            distractors = listOf(
                "They collect rainwater for swimming",
                "They grow edible desert moss",
                "They keep shells soft during winter",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_09",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Paper money was first used regularly in China during the Tang and Song dynasties. Merchants liked it because heavy strings of metal coins were difficult to haul across long trade routes.",
            question = "Why did merchants welcome paper money?",
            correctOption = "Metal coins were heavy to transport",
            distractors = listOf(
                "Paper notes lasted longer in rain",
                "Metal mining was banned by law",
                "Paper bills could double as maps",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_easy_10",
            difficulty = ChallengeDifficulty.EASY,
            passage = "Morning dew forms when warm humid air touches grass blades that cooled overnight. As the air chills near the leaves, invisible water vapor condenses into tiny droplets.",
            question = "What causes water vapor to turn into morning dew?",
            correctOption = "Humid air cooling against cold grass",
            distractors = listOf(
                "Roots pumping water out of leaves",
                "Light drizzle before sunrise",
                "Wind blowing ocean mist inland",
            ),
        ),

        // MEDIUM (10)
        ReadingPromptTemplate(
            id = "read_med_01",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "In a 12-week study, two groups read the same history chapter before bed. One group used paper pages under warm lamp light, while the other used bright backlit tablets. Although both groups remembered equal facts the next morning, tablet readers took 22 minutes longer to fall asleep.",
            question = "How did the two reading groups differ in the study?",
            correctOption = "Tablet readers took longer to fall asleep",
            distractors = listOf(
                "Paper readers recalled twice as many facts",
                "Tablet readers finished the chapter faster",
                "Paper readers woke up earlier in the night",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_02",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "Japanese bullet trains once created loud sonic booms whenever they exited narrow tunnels at high speed. Engineers redesigned the train noses to resemble a kingfisher's beak, which dives into water with barely a splash. The new shape cut tunnel noise, lowered air resistance, and reduced electricity use by fifteen percent.",
            question = "Besides quieting tunnels, what benefit did the kingfisher-inspired nose provide?",
            correctOption = "It lowered air drag and cut power use by 15%",
            distractors = listOf(
                "It allowed trains to run without steel rails",
                "It doubled passenger seating in front cars",
                "It eliminated the need for braking systems",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_03",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "When a forest fire sweeps slowly through dry undergrowth, some lodgepole pine cones actually benefit. Their scales are sealed shut with resin that melts only under high heat. Once the fire clears competing shade trees, the opened cones drop seeds onto sunlit, ash-rich soil.",
            question = "Why do certain lodgepole pine cones wait for a fire before opening?",
            correctOption = "Heat melts their resin seal and exposes sunlit soil",
            distractors = listOf(
                "Smoke turns pine needles into fresh seeds",
                "Firefighters plant them after clearing ash",
                "Cold ash freezes the cone until spring",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_04",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "For centuries, mapmakers drew sea monsters along unexplored ocean edges, yet practical sailors cared far more about prevailing winds. A vessel sailing east across the North Atlantic often took a northern arc to catch tailwinds, even though a straight line looked shorter on flat paper. What mattered at sea was travel time, not ruler distance.",
            question = "Why did sailors avoid the straightest-looking line on a flat map?",
            correctOption = "Following winds could make a longer arc faster",
            distractors = listOf(
                "Flat maps hid every northern island",
                "Compasses failed near the middle of oceans",
                "Sea monsters blocked straight trade lanes",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_05",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "During a busy week, Maya tracked every interruption at her desk. Messages that took only 20 seconds to answer still cost her about 15 minutes of lost concentration afterward. When she began checking messages just three times a day, she completed the same workload two hours earlier.",
            question = "Why did brief 20-second messages slow Maya down so much?",
            correctOption = "Regaining deep concentration took roughly 15 minutes each time",
            distractors = listOf(
                "Her phone battery drained during work hours",
                "She spent two hours typing each reply",
                "Checking messages three times broke her schedule",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_06",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "Unlike modern steel bridges that rely on tension cables, Roman stone arches stay standing through compression. Every wedge-shaped stone pushes inward and downward against its neighbors as weight crosses the top. Removing a single center keystone would collapse the span, yet properly loaded arches have survived two thousand winters.",
            question = "What keeps a Roman stone arch bridge standing under heavy weight?",
            correctOption = "Wedge stones pressing tightly against each other",
            distractors = listOf(
                "Hidden iron tension cables inside the mortar",
                "Removing the keystone after mortar dries",
                "Lightweight wooden frames beneath the river",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_07",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "Arctic foxes grow thick white coats in winter and shorter brown coats in summer. Beyond camouflage against snow or tundra rocks, the winter coat traps dense pockets of still air close to the skin. Because still air conducts very little heat, the fox can rest comfortably even when temperatures plunge far below freezing.",
            question = "How does the fox's winter coat keep it warm apart from camouflage?",
            correctOption = "It traps still air that slows heat loss",
            distractors = listOf(
                "White fur absorbs extra heat from moonlight",
                "Shorter winter hairs block freezing rain",
                "Brown summer fur stays underneath all year",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_08",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "A neighborhood bakery noticed that displaying twenty pastry varieties caused customers to linger longer in line while buying fewer items overall. When the owner narrowed the morning menu to six favorites, decisions sped up and daily revenue rose. Facing too many choices made shoppers hesitate and often leave empty-handed.",
            question = "Why did daily revenue increase after the bakery cut its menu from 20 to 6 items?",
            correctOption = "Fewer choices reduced customer hesitation and sped up orders",
            distractors = listOf(
                "The bakery tripled the price of every pastry",
                "Six items required no oven baking at all",
                "Shoppers preferred waiting in longer lines",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_09",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "Earthworms rarely drown in shallow rain puddles because they breathe directly through moist skin. However, heavy downpours saturate soil pores and flush out dissolved oxygen faster than worms can absorb it underground. Climbing to the surface also lets them travel across wet pavement far more quickly than tunneling through mud.",
            question = "Why do earthworms surface after heavy rain?",
            correctOption = "Low oxygen in soaked soil and faster travel on wet ground",
            distractors = listOf(
                "Rainwater dissolves their skin within minutes",
                "Sunlight dries out deep underground tunnels",
                "Puddles wash worms upward against their will",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_med_10",
            difficulty = ChallengeDifficulty.MEDIUM,
            passage = "When violin makers compare centuries-old instruments with modern builds, blindfolded concert players often cannot tell them apart by sound alone. Modern makers now measure wood density and resonance frequencies with precision tools rather than copying shapes blindly. Craftsmanship, not age itself, drives most of the tone quality.",
            question = "What do blindfolded tests suggest about violin sound quality?",
            correctOption = "Modern craftsmanship can match older violins when tested blind",
            distractors = listOf(
                "Old varnish automatically makes any wood sound superior",
                "Modern players dislike resonance measurements",
                "Only violins over three hundred years old hold their tune",
            ),
        ),

        // HARD (10)
        ReadingPromptTemplate(
            id = "read_hard_01",
            difficulty = ChallengeDifficulty.HARD,
            passage = "Cities that add extra highway lanes to ease traffic often discover that congestion returns to its former level within a few years. Wider roads temporarily lower commute times, prompting residents who previously took trains or traveled off-peak to switch back to driving. Traffic engineers call this rebound 'induced demand': road supply itself generates new vehicle trips.",
            question = "Which statement best captures the lesson of 'induced demand'?",
            correctOption = "Expanding road capacity encourages more driving, offsetting initial time savings",
            distractors = listOf(
                "Wider highways permanently eliminate train commuting across a city",
                "Traffic worsens solely because population doubles every two years",
                "Drivers prefer congested lanes over shorter off-peak commutes",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_02",
            difficulty = ChallengeDifficulty.HARD,
            passage = "During World War II, statistician Abraham Wald examined bullet holes on returning bombers to decide where to add armor. Military planners initially wanted to reinforce the wings and tail, where returning planes showed the heaviest damage. Wald argued the opposite: armor belonged on the engines and cockpit, because planes hit there rarely made it back to be counted.",
            question = "Why did Wald disagree with armoring the most-damaged areas of returning planes?",
            correctOption = "Returning planes only showed non-fatal hits; fatal hit zones were missing from the sample",
            distractors = listOf(
                "Wings were already too heavy to fly with extra aluminum",
                "Enemy fighters never aimed at bomber tails during daylight",
                "Engine armor was cheaper and faster to rivet than wing plates",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_03",
            difficulty = ChallengeDifficulty.HARD,
            passage = "A team studying river mussels observed that beds downstream of beaver dams stayed stable during droughts, whereas beds in straightened channels died off. Beaver ponds slow spring runoff so groundwater recharges the banks gradually through summer. Consequently, restoring small wetlands often protects downstream wildlife better than building concrete embankments.",
            question = "What can be inferred about straightened concrete river channels during drought?",
            correctOption = "They fail to hold enough groundwater to sustain mussel beds through dry months",
            distractors = listOf(
                "They attract too many beavers that eat river mussels",
                "Concrete channels evaporate faster solely due to sunlight",
                "Straightened channels completely stop spring runoff from flowing",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_04",
            difficulty = ChallengeDifficulty.HARD,
            passage = "App-design researchers tested two versions of a news feed: one with numbered pages and one with endless scrolling. Users reading the endless feed spent 38 percent longer on the app yet rated their session as less satisfying afterward. Without natural stopping cues like the bottom of a page, people kept checking for one more item out of habit rather than interest.",
            question = "What explains the gap between time spent and satisfaction in the endless feed?",
            correctOption = "Lack of stopping cues prolonged habitual browsing past genuine interest",
            distractors = listOf(
                "Numbered pages loaded faster on mobile connections",
                "Endless feeds hid all news headlines from readers",
                "Readers always enjoy longer sessions regardless of layout",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_05",
            difficulty = ChallengeDifficulty.HARD,
            passage = "In 1924, astronomers still debated whether fuzzy spiral smudges in telescopes were gas clouds inside our Milky Way or distant galaxies of their own. By measuring pulsating Cepheid stars inside the Andromeda nebula, Edwin Hubble calculated a distance far exceeding the known edge of our galaxy. One calibrated yardstick abruptly multiplied the perceived scale of the universe.",
            question = "How did Hubble settle the debate over spiral smudges like Andromeda?",
            correctOption = "He measured pulsating stars to show Andromeda lay far outside the Milky Way",
            distractors = listOf(
                "He proved all Cepheid stars were nearby glowing gas clouds",
                "He built a spacecraft to photograph Andromeda up close",
                "He showed the Milky Way had no measurable edges at all",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_06",
            difficulty = ChallengeDifficulty.HARD,
            passage = "When economists compare countries with strict privacy defaults against those using opt-out forms, organ-donation and savings rates diverge sharply. Even when switching takes under thirty seconds, most people stick with whichever option is pre-selected. Designing a default therefore acts not as a neutral baseline, but as a silent recommendation.",
            question = "Which conclusion is best supported by the passage?",
            correctOption = "Pre-selected defaults strongly steer human choices even when changing them is easy",
            distractors = listOf(
                "People refuse to alter defaults whenever forms take over ten minutes",
                "Privacy laws determine whether citizens save money for retirement",
                "Opt-out forms always double participation compared to every law",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_07",
            difficulty = ChallengeDifficulty.HARD,
            passage = "Early electric streetcars did not replace horse-drawn omnibuses overnight because cities lacked reliable power grids. Instead, power companies began selling surplus daytime electricity to factories, which stabilized grid revenue and lowered costs for evening transit. Transit and industry scaled together—neither succeeded purely on its own demand.",
            question = "According to the passage, what enabled electric streetcars to become viable?",
            correctOption = "Shared grid demand with daytime factories made power supply economical",
            distractors = listOf(
                "Horse-drawn omnibuses were banned before power grids existed",
                "Factories generated free electricity using streetcar brakes",
                "Evening transit ran without relying on city power grids",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_08",
            difficulty = ChallengeDifficulty.HARD,
            passage = "Students who reread highlighted textbook chapters often feel fluent because familiar sentences glide smoothly across their eyes. Yet when tested a week later, students who closed the book and tried to recall key ideas from memory outperformed rereaders by a wide margin. Effortful struggle during study signals real learning, whereas effortless recognition often masks shallow memory.",
            question = "Why can rereading highlighted notes mislead students?",
            correctOption = "Smooth recognition feels like mastery even though recall remains weak",
            distractors = listOf(
                "Highlighting ink physically fades before the weekly test",
                "Closed-book recall works only for short math formulas",
                "Students who reread never remember anything the next day",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_09",
            difficulty = ChallengeDifficulty.HARD,
            passage = "Before standard time zones arrived in the 1880s, every town set noon by when the sun stood highest overhead. That worked smoothly for stagecoaches, yet created chaos for railways crossing dozens of local clocks each afternoon. Standardizing hourly zones traded strict solar accuracy for predictable coordination across long distances.",
            question = "What trade-off did standard time zones make?",
            correctOption = "They gave up exact local solar noon in exchange for reliable regional schedules",
            distractors = listOf(
                "They forced stagecoaches to travel only after sunset",
                "They made every town align its clock with the nearest ocean port",
                "They eliminated differences in daylight hours across seasons",
            ),
        ),
        ReadingPromptTemplate(
            id = "read_hard_10",
            difficulty = ChallengeDifficulty.HARD,
            passage = "Soil scientists comparing monoculture cornfields with mixed-cover fields after intense storms found starkly different water runoff. Bare soil between uniform rows crusted over, sending muddy rain straight into ditches, whereas diverse roots kept channels open like a sponge. Yield metrics in a dry August often hide how badly simplified soil fails when extreme rain arrives.",
            question = "What point does the author make about monoculture yield metrics?",
            correctOption = "Normal-weather yields can overlook soil fragility exposed by heavy storms",
            distractors = listOf(
                "Mixed-cover fields produce zero corn during dry August weather",
                "Crusting over bare soil helps store extra rainwater underground",
                "Storm runoff improves river clarity near simplified farms",
            ),
        ),
    )

    fun pick(
        difficulty: ChallengeDifficulty,
        avoidIds: Set<String>,
        random: Random,
    ): MindChallenge.MultipleChoice {
        val pool = entries.filter { it.difficulty == difficulty }
        val filtered = pool.filterNot { it.id in avoidIds }.ifEmpty { pool }
        val chosen = filtered[random.nextInt(filtered.size)]
        val options = (listOf(chosen.correctOption) + chosen.distractors).shuffled(random)
        return MindChallenge.MultipleChoice(
            id = chosen.id,
            category = ChallengeCategory.READING,
            difficulty = difficulty,
            passage = chosen.passage,
            prompt = chosen.question,
            options = options,
            correctIndex = options.indexOf(chosen.correctOption),
        )
    }
}
