import 'package:flutter_test/flutter_test.dart';
import 'package:antigem/skills/local_skill_registry.dart';

void main() {
  group('LocalSkillRegistry', () {
    test('always includes safety and orchestration guidance', () {
      final result = LocalSkillRegistry.instructionsFor('hello');
      expect(result, contains('SECURITY & PRIVACY'));
      expect(result, contains('PLANNING & ORCHESTRATION'));
    });

    test('routes game requests to game development and verified game data skills', () {
      final result = LocalSkillRegistry.instructionsFor('game development and game data');
      expect(result, contains('GAME DEVELOPMENT'));
      expect(result, contains('GAME DATA & MECHANICS'));
    });

    test('routes research requests to source verification and browser guidance', () {
      final result = LocalSkillRegistry.instructionsFor('research this website and search sources');
      expect(result, contains('RESEARCH & SOURCE VERIFICATION'));
      expect(result, contains('BROWSER & SEARCH TOOLS'));
    });

    test('routes legal requests to jurisdiction-aware legal research', () {
      final result = LocalSkillRegistry.instructionsFor('legal research about law');
      expect(result, contains('LEGAL RESEARCH'));
      expect(result, contains('jurisdiction'));
    });

    test('routes coding requests to debugging and Flutter Android guidance', () {
      final result = LocalSkillRegistry.instructionsFor('debug Flutter Android APK build');
      expect(result, contains('CODING & DEBUGGING'));
      expect(result, contains('FLUTTER & ANDROID'));
      expect(result, contains('TESTING & REVIEW'));
    });

    test('routes Hindi voice requests to voice and chat guidance', () {
      final result = LocalSkillRegistry.instructionsFor('हिंदी आवाज़ से कमांड बोलकर');
      expect(result, contains('VOICE & CHAT ROUTING'));
      expect(result, contains('retry path'));
    });

    test('distinguishes dataset preparation and fine-tuning from prompt skills', () {
      final result = LocalSkillRegistry.instructionsFor('train model dataset fine-tune');
      expect(result, contains('DATASET PREPARATION'));
      expect(result, contains('FINE-TUNING & EVALUATION'));
      expect(result, contains('prompt skills are not weight training'));
    });

    test('routes local GGUF model questions to Android local model checks', () {
      final result = LocalSkillRegistry.instructionsFor('Llama local model GGUF');
      expect(result, contains('ANDROID LOCAL MODEL'));
      expect(result, contains('memory/context requirements'));
    });
  });
}
