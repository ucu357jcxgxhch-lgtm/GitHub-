import 'package:flutter/material.dart';
import 'package:llamadart/llamadart.dart';
import 'skills/local_skill_registry.dart';

void main() => runApp(const AntiGemApp());

class AntiGemApp extends StatelessWidget {
  const AntiGemApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'AntiGem',
      theme: ThemeData(colorSchemeSeed: Colors.indigo, useMaterial3: true),
      home: const ChatScreen(),
    );
  }
}

class ChatScreen extends StatefulWidget {
  const ChatScreen({super.key});

  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends State<ChatScreen> {
  // छोटा GGUF मॉडल; बदलना हो तो सिर्फ़ यह लाइन बदलें
  static const _modelUrl =
      'hf://bartowski/Llama-3.2-1B-Instruct-GGUF/Llama-3.2-1B-Instruct-Q4_K_M.gguf';

  // जवाब की अधिकतम लंबाई (टोकन में)
  static const _maxTokens = 40;

  // मॉडल को भेजे जाने वाले आख़िरी मैसेज की संख्या
  static const _historyLimit = 2;

  final _controller = TextEditingController();
  final _messages = <_Message>[];
  final _history = <LlamaChatMessage>[];
  LlamaEngine? _engine;
  bool _busy = false;
  String _status = 'मॉडल लोड हो रहा है…';

  @override
  void initState() {
    super.initState();
    _loadModel();
  }

  Future<void> _loadModel() async {
    try {
      final engine = await LlamaEngine.load(
        LlamaModel(ModelSource.parse(_modelUrl)),
      );
      setState(() {
        _engine = engine;
        _status = 'तैयार';
      });
    } catch (e) {
      setState(() => _status = 'मॉडल लोड नहीं हुआ: $e');
    }
  }

  List<LlamaChatMessage> _recentHistory() {
    if (_history.length <= _historyLimit) return List.of(_history);
    return _history.sublist(_history.length - _historyLimit);
  }

  Future<void> _send() async {
    final text = _controller.text.trim();
    if (text.isEmpty || _busy || _engine == null) return;
    _controller.clear();

    _history.add(LlamaChatMessage.fromText(
      role: LlamaChatRole.user,
      text: '${text}4{LocalSkillRegistry.instructionsFor(text)}',
    ));
    final idx = _messages.length + 1;
    setState(() {
      _messages.add(_Message(text, isUser: true));
      _messages.add(_Message('…', isUser: false));
      _busy = true;
    });

    final buffer = StringBuffer();
    try {
      await for (final chunk in _engine!.create(
        _recentHistory(),
        params: const GenerationParams(maxTokens: _maxTokens),
      )) {
        buffer.write(chunk.choices.first.delta.content ?? '');
        setState(() => _messages[idx] =
            _Message(buffer.toString(), isUser: false));
      }
      _history.add(LlamaChatMessage.fromText(
        role: LlamaChatRole.assistant,
        text: buffer.toString(),
      ));
    } catch (e) {
      setState(() => _messages[idx] = _Message('गड़बड़ी: $e', isUser: false));
    } finally {
      setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _engine?.dispose();
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(
        title: const Text('AntiGem'),
        bottom: PreferredSize(
          preferredSize: const Size.fromHeight(20),
          child: Padding(
            padding: const EdgeInsets.only(bottom: 4),
            child: Text(_status, style: const TextStyle(fontSize: 12)),
          ),
        ),
      ),
      body: Column(
        children: [
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: _messages.length,
              itemBuilder: (context, i) {
                final m = _messages[i];
                return Align(
                  alignment:
                      m.isUser ? Alignment.centerRight : Alignment.centerLeft,
                  child: Container(
                    margin: const EdgeInsets.symmetric(vertical: 4),
                    padding:
                        const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                    decoration: BoxDecoration(
                      color: m.isUser
                          ? scheme.primaryContainer
                          : scheme.surfaceContainerHighest,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Text(m.text),
                  ),
                );
              },
            ),
          ),
          if (_busy) const LinearProgressIndicator(),
          SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.all(8),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _controller,
                      onSubmitted: (_) => _send(),
                      decoration: const InputDecoration(
                        hintText: 'संदेश लिखें…',
                        border: OutlineInputBorder(),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  IconButton.filled(
                    onPressed: _send,
                    icon: const Icon(Icons.send),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _Message {
  final String text;
  final bool isUser;
  _Message(this.text, {required this.isUser});
}
