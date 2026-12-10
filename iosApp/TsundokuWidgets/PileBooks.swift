import Foundation

/// Mirrors the Kotlin `WidgetPileBook`: the iOS widget runs without Kotlin, so the dust and look rules are
/// repeated here.
struct WidgetPileBook: Decodable {
    var id: String
    var since: String
    /// Optional so a snapshot that leaves it out still reads.
    var reading: Bool?

    var isReading: Bool { reading ?? false }
}

enum DustStage: Int, Comparable {
    case clean
    case light
    case thick
    case cobweb
    case spider

    static func < (lhs: DustStage, rhs: DustStage) -> Bool { lhs.rawValue < rhs.rawValue }
}

extension WidgetPileBook {
    static let lightDustFromDays = 14
    static let thickDustFromDays = 30
    static let cobwebFromDays = 60
    static let spiderFromDays = 120

    /// Worked out while drawing, not stored, so the dust keeps settling while the app stays closed.
    func dust(on today: String) -> DustStage {
        if isReading { return .clean }
        guard let days = IsoDay.days(from: since, to: today) else { return .clean }
        switch days {
        case Self.spiderFromDays...: return .spider
        case Self.cobwebFromDays...: return .cobweb
        case Self.thickDustFromDays...: return .thick
        case Self.lightDustFromDays...: return .light
        default: return .clean
        }
    }

    /// Picked from the id the same way as on Android, so a book looks the same on every redraw.
    func look(colours: Int) -> PileBookLook {
        let hash = fnv1a(id)

        func part(_ shiftBits: UInt64, _ steps: Int) -> Int { Int((hash >> shiftBits) & 0xFFFF) % steps }
        return PileBookLook(
            colour: part(0, colours),
            length: 0.72 + CGFloat(part(8, 25)) / 100,
            shift: CGFloat(part(16, 17) - 8) / 100,
            thickness: 0.8 + CGFloat(part(24, 41)) / 100,
            pagesOut: part(32, 5) == 0,
            seed: hash
        )
    }
}

struct PileBookLook {
    let colour: Int
    let length: CGFloat
    let shift: CGFloat
    let thickness: CGFloat
    let pagesOut: Bool
    /// Seed for the dust grains, so they don't move between redraws.
    let seed: UInt64
}

/// FNV-1a, 64 bit, over UTF-16 code units: the same hash the Kotlin side takes of a `String`.
func fnv1a(_ text: String) -> UInt64 {
    var hash: UInt64 = 0xCBF2_9CE4_8422_2325
    for unit in text.utf16 {
        hash ^= UInt64(unit)
        hash = hash &* 0x0000_0100_0000_01B3
    }
    return hash
}

/// SplitMix64: a small seeded generator, so dust grains and fluff land in the same place on every
/// redraw. Its numbers differ from Kotlin's `Random`; only the books' looks have to match Android.
struct SeededRandom {
    private var state: UInt64

    init(seed: UInt64) { state = seed }

    mutating func next() -> UInt64 {
        state = state &+ 0x9E37_79B9_7F4A_7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58_476D_1CE4_E5B9
        z = (z ^ (z >> 27)) &* 0x94D0_49BB_1331_11EB
        return z ^ (z >> 31)
    }

    mutating func nextFloat() -> CGFloat { CGFloat(next() >> 40) / CGFloat(1 << 24) }

    mutating func nextInt(_ bound: Int) -> Int { Int(next() % UInt64(bound)) }

    mutating func nextBool() -> Bool { next() & 1 == 0 }
}
