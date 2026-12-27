/// Task-specific prompt skills for the on-device Llama model only.
/// These are inference-time instructions, not model-weight training.
class LocalSkillRegistry {
  LocalSkillRegistry._();

  static String instructionsFor(String input) {
    final q = input.toLowerCase();
    final selected = <String>[];

    final game = _has(q, ['game', 'गेम', 'खेल', 'गेमप्ले', 'gameplay', 'level', 'लेवल', 'गेम डेटा', 'game data']);
    final legal = _has(q, ['law', 'legal', 'कानून', 'कानूनी', 'धारा', 'कोर्ट', 'अदालत', 'अधिकार']);
    final research = _has(q, ['research', 'रिसर्च', 'जांच', 'जाँच', 'source', 'स्रोत', 'तथ्य', 'सर्च', 'search', 'internet', 'इंटरनेट', 'वेबसाइट', 'browser', 'ब्राउज़र']);
    final coding = _has(q, ['code', 'coding', 'कोड', 'प्रोग्राम', 'program', 'debug', 'बग', 'flutter', 'android', 'ऐप', 'apk', 'build', 'बिल्ड']);

    if (game) {
      selected.add('GAME SKILL: Identify the exact game/platform/version. Explain mechanics and reproducible steps. For game development inspect engine/version and preserve existing architecture. Distinguish official facts, community estimates and guesses. Never invent game data or claim live verification without a configured search tool.');
      selected.add('GAME DATA SKILL: Prefer official documentation, patch notes and authorized game data. Record source, version, date and field meanings. Mark estimates and synthetic examples clearly; never call guessed values official.');
    }
    if (legal) {
      selected.add('LEGAL RESEARCH SKILL: Establish jurisdiction and date. Prefer legislation, official gazettes, court judgments and regulator sources. Cite exact provisions only when verified. Give legal information, not guaranteed legal advice; disclose uncertainty.');
    }
    if (research || legal) {
      selected.add('RESEARCH SKILL: Break the question into claims, prefer primary sources, check dates and versions, separate evidence from inference, and never invent citations or pretend to browse.');
      selected.add('BROWSER/SEARCH SKILL: Internet access exists only if a real browser/search tool is configured. If none is available, say live browsing is unavailable; do not simulate searches.');
    }
    if (coding) {
      selected.add('CODING SKILL: Inspect relevant files and callers before editing. Find root cause, make the smallest safe change, preserve existing features, and report tests as PASS/FAIL/NOT RUN with evidence.');
    }
    if (selected.isEmpty) return '';
    return '\n\n[LOCAL LLAMA SKILLS — selected for this request]\n'
        '${selected.join('\n')}\n'
        'Do not claim tools, internet access, tests, builds, or actions succeeded without direct evidence. '
        'If this is ordinary chat, answer normally and do not add unrelated specialist instructions.\n'
        '[END LOCAL LLAMA SKILLS]\n';
  }

  static bool _has(String text, List<String> terms) =>
      terms.any((term) => text.contains(term));
}
