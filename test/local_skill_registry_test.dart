import 'package:flutter_test/flutter_test.dart';
import 'package:antigem/skills/local_skill_registry.dart';

void main() {
  group('LocalSkillRegistry', () {
    test('always includes safety and orchestration guidance', () {
      final result = LocalSkillRegistry.instructionsFor('hello');
      expect(result, contains('SECURITY & PRIVACY'));
      expect(result, contains('PLANNING & ORCHESTRATION'));
    });

    test('routes game and coding requests to relevant skills', () {
      final result = LocalSkillRegistry.instructionsFor('game development code');
      expect(result, contains('GAME DEVELOPMENT'));
      expect(result, contains('CODING & DEBUGGING'));
    });

    test('does not claim skills perform model training', () {
      final result = LocalSkillRegistry.instructionsFor('train model dataset');
      expect(result, contains('prompt skills are not weight training'));
    });
  });
}
