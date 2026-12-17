package com.boxingtrainer.app.data

enum class Category(val label: String) {
    PUNCH("Punches"),
    DEFENSE("Defense"),
    FOOTWORK("Footwork"),
    COMBO("Combos")
}

data class Technique(
    val id: String,
    val name: String,
    val category: Category,
    val summary: String,
    val steps: List<String>,
    val tips: List<String>,
    val reps: Int,
    val sets: Int
)

object Techniques {

    val all: List<Technique> = listOf(
        // ---------- Punches ----------
        Technique(
            "jab", "1 · Jab", Category.PUNCH,
            "Fast, straight punch with the lead hand. Sets up everything else.",
            listOf(
                "Start in your stance, lead hand at cheek height.",
                "Extend the lead fist straight out, rotating it palm-down as it travels.",
                "Step slightly forward with the lead foot, rear foot follows.",
                "Snap it back along the same line to your cheek."
            ),
            listOf(
                "Keep your rear hand glued to your chin.",
                "Exhale sharply on every punch.",
                "Don't drop the hand before you throw it."
            ),
            reps = 20, sets = 3
        ),
        Technique(
            "cross", "2 · Cross", Category.PUNCH,
            "Powerful straight punch with the rear hand, driven by the hips.",
            listOf(
                "Push off the ball of your rear foot and rotate the hips and shoulders.",
                "Throw the rear hand straight to the target, palm turning down.",
                "Pivot the rear heel out; weight shifts onto the lead leg.",
                "Return the hand to your chin and reset your stance."
            ),
            listOf(
                "Power comes from the floor up, not the arm.",
                "Keep your chin tucked behind the lead shoulder.",
                "Reset to your stance after every cross."
            ),
            reps = 20, sets = 3
        ),
        Technique(
            "lead-hook", "3 · Lead hook", Category.PUNCH,
            "Short, circular punch with the lead hand to the head or body.",
            listOf(
                "Elbow up, forearm roughly parallel to the floor.",
                "Pivot on the lead foot and rotate the whole body into the punch.",
                "The fist travels in a tight arc; thumb faces down or inward.",
                "Rotate back and recover to guard."
            ),
            listOf(
                "Turn the body; don't swing the arm.",
                "Keep the arc tight, elbow angle near 90 degrees.",
                "Keep your rear hand up to guard."
            ),
            reps = 15, sets = 3
        ),
        Technique(
            "rear-hook", "4 · Rear hook", Category.PUNCH,
            "Rear-hand hook, usually thrown after a lead hook or as a counter.",
            listOf(
                "Pivot on the rear foot, rotating the hips and torso toward the lead side.",
                "Rear elbow raised, fist arcs horizontally.",
                "Land with a stable base, then rotate back to stance."
            ),
            listOf(
                "Don't lean off-balance; keep weight centered.",
                "Keep the lead hand up to protect against counters."
            ),
            reps = 15, sets = 3
        ),
        Technique(
            "lead-upper", "5 · Lead uppercut", Category.PUNCH,
            "Rising punch with the lead hand, aimed at the chin or solar plexus.",
            listOf(
                "Dip slightly by bending the lead knee.",
                "Drive up through the legs, fist travelling upward palm-facing you.",
                "Keep the elbow tight to your body.",
                "Return to guard."
            ),
            listOf(
                "Don't drop the hand too low, as that telegraphs the punch.",
                "Short and sharp beats big and looping."
            ),
            reps = 15, sets = 3
        ),
        Technique(
            "rear-upper", "6 · Rear uppercut", Category.PUNCH,
            "Rising rear-hand punch, great as a follow-up inside.",
            listOf(
                "Bend the rear knee and drop the shoulder slightly.",
                "Drive up and rotate the hips as the fist rises on a vertical line.",
                "Keep the lead hand high for protection.",
                "Recover to stance."
            ),
            listOf(
                "Use at close range, inside the jab's reach.",
                "Don't lean back as you punch."
            ),
            reps = 15, sets = 3
        ),
        Technique(
            "overhand", "Overhand right", Category.PUNCH,
            "Looping power punch over the opponent's guard.",
            listOf(
                "Rotate the hips and shoulders while stepping slightly off-line.",
                "Arc the rear hand over the top, landing with the knuckles.",
                "Recover quickly to guard."
            ),
            listOf(
                "Throw it from a slight crouch, not upright.",
                "Don't use it constantly; it's a surprise punch."
            ),
            reps = 12, sets = 3
        ),
        Technique(
            "body-shot", "Body hook", Category.PUNCH,
            "Hook to the liver or ribs to take away your opponent's legs.",
            listOf(
                "Bend the knees to drop your level; don't just bend at the waist.",
                "Rotate through the hips and drive the hook into the ribs.",
                "Come back up with your hands high."
            ),
            listOf(
                "Level change first, punch second.",
                "Follow with a head shot when the guard drops."
            ),
            reps = 15, sets = 3
        ),

        // ---------- Defense ----------
        Technique(
            "guard", "High guard", Category.DEFENSE,
            "Your base defensive position: gloves protecting the face.",
            listOf(
                "Gloves at cheekbones, elbows tucked against the ribs.",
                "Chin down and slightly tucked behind the shoulder.",
                "Eyes looking through the gap between your gloves."
            ),
            listOf(
                "Relaxed shoulders; tension wastes energy.",
                "Return to guard after every punch."
            ),
            reps = 10, sets = 3
        ),
        Technique(
            "slip", "Slip", Category.DEFENSE,
            "Move your head off the centerline so a straight punch misses.",
            listOf(
                "Bend the knees slightly and rotate the shoulders to one side.",
                "Move the head just a few inches outside the incoming punch.",
                "Return to center, ready to counter."
            ),
            listOf(
                "Small movements; do not lean away from the punch.",
                "Keep your eyes on your opponent."
            ),
            reps = 20, sets = 3
        ),
        Technique(
            "bob-weave", "Bob and weave", Category.DEFENSE,
            "Duck under hooks by moving in a U shape.",
            listOf(
                "Bend the knees to dip under the punch.",
                "Move your head in a U shape to the opposite side.",
                "Rise back to stance with hands up."
            ),
            listOf(
                "Bend with the legs, not the back.",
                "Come up on the inside, ready to counter."
            ),
            reps = 15, sets = 3
        ),
        Technique(
            "parry", "Parry", Category.DEFENSE,
            "Redirect a punch with a small slap of the glove.",
            listOf(
                "Use a small, quick motion of the lead or rear hand.",
                "Redirect the punch slightly off line.",
                "Immediately counter."
            ),
            listOf(
                "Don't reach; let the punch come to you.",
                "Parry and counter in one motion."
            ),
            reps = 20, sets = 3
        ),
        Technique(
            "shoulder-roll", "Shoulder roll", Category.DEFENSE,
            "Deflect straight punches off the lead shoulder, then counter.",
            listOf(
                "Turn your lead shoulder up to protect your chin.",
                "Rotate the torso so the punch glances off the shoulder.",
                "Fire back a cross or hook as you roll out."
            ),
            listOf(
                "Keep your rear hand high.",
                "Best for experienced boxers, so practice slowly first."
            ),
            reps = 15, sets = 3
        ),

        // ---------- Footwork ----------
        Technique(
            "stance", "Stance and balance", Category.FOOTWORK,
            "The foundation of every technique.",
            listOf(
                "Feet slightly wider than shoulders, lead foot forward.",
                "Rear heel lifted, weight on the balls of the feet.",
                "Knees soft, chin down, hands up."
            ),
            listOf(
                "Never cross your feet.",
                "Stay light; don't flat-foot."
            ),
            reps = 10, sets = 3
        ),
        Technique(
            "step-slide", "Step and slide", Category.FOOTWORK,
            "Move forward, back and sideways while staying balanced.",
            listOf(
                "Move the foot closest to the direction you're travelling first.",
                "Let the other foot follow the same distance.",
                "Keep the feet the same distance apart throughout."
            ),
            listOf(
                "Push off the trailing leg.",
                "Stay on the balls of your feet."
            ),
            reps = 20, sets = 3
        ),
        Technique(
            "pivot", "Pivot", Category.FOOTWORK,
            "Rotate on the lead foot to change angle and escape.",
            listOf(
                "Plant the ball of the lead foot.",
                "Swing the rear leg around in an arc.",
                "Finish in stance, facing your opponent from a new angle."
            ),
            listOf(
                "Combine with a jab as you exit.",
                "Keep your hands up while turning."
            ),
            reps = 12, sets = 3
        ),
        Technique(
            "circle", "Lateral circling", Category.FOOTWORK,
            "Circle around your opponent to create angles.",
            listOf(
                "Circle away from the opponent's power hand.",
                "Step with the lead foot, then the rear foot.",
                "Throw a jab as you move."
            ),
            listOf(
                "Small steps, never crossing the feet.",
                "Keep your head off the centerline."
            ),
            reps = 20, sets = 3
        ),

        // ---------- Combos ----------
        combo("combo-12", "1-2 · Jab, cross", "The classic. Learn this before anything else.",
            listOf("1 · Jab", "2 · Cross"), 20),
        combo("combo-112", "1-1-2 · Double jab, cross", "Use the first jab to find range.",
            listOf("1 · Jab", "1 · Jab", "2 · Cross"), 20),
        combo("combo-123", "1-2-3 · Jab, cross, hook", "The bread-and-butter three punch combination.",
            listOf("1 · Jab", "2 · Cross", "3 · Lead hook"), 15),
        combo("combo-1232", "1-2-3-2 · Jab, cross, hook, cross", "Finish with the power hand.",
            listOf("1 · Jab", "2 · Cross", "3 · Lead hook", "2 · Cross"), 15),
        combo("combo-12slip2", "1-2-slip-2", "Offense and defense in one: slip the counter, then fire back.",
            listOf("1 · Jab", "2 · Cross", "Slip right", "2 · Cross"), 12),
        combo("combo-1636", "1-6-3-2 · Jab, uppercut, hook, cross", "Mix levels to break through the guard.",
            listOf("1 · Jab", "6 · Rear uppercut", "3 · Lead hook", "2 · Cross"), 12),
        combo("combo-3b", "1-2-3 body-head", "Jab, cross, then a body hook and head hook.",
            listOf("1 · Jab", "2 · Cross", "Body hook", "3 · Lead hook"), 12),
        combo("combo-1bob", "1-2-3-bob-2-3", "Hit, duck the counter hook, return fire.",
            listOf("1 · Jab", "2 · Cross", "3 · Lead hook", "Bob and weave", "2 · Cross", "3 · Lead hook"), 10)
    )

    private fun combo(
        id: String,
        name: String,
        summary: String,
        punches: List<String>,
        reps: Int
    ) = Technique(
        id = id,
        name = name,
        category = Category.COMBO,
        summary = summary,
        steps = punches.mapIndexed { i, p -> "${i + 1}. $p" },
        tips = listOf(
            "Start slow and build speed once your form is clean.",
            "Keep your guard up between punches.",
            "Breathe out on each punch."
        ),
        reps = reps,
        sets = 3
    )

    val combos: List<Technique> get() = all.filter { it.category == Category.COMBO }

    fun byId(id: String?): Technique? = all.firstOrNull { it.id == id }
}
