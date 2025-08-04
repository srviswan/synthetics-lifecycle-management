import React, { useRef, useState, useEffect } from 'react';
import Editor from '@monaco-editor/react';
import { Box, Typography, Button } from '@mui/material';

const PythonRuleEditor = ({ value, onChange, referenceData = {}, theme = 'vs-dark' }) => {
  const editorRef = useRef(null);
  const [isEditorReady, setIsEditorReady] = useState(false);
  
  // Debug reference data changes
  useEffect(() => {
    console.log('📊 PythonRuleEditor received reference data:', {
      keys: Object.keys(referenceData),
      lengths: Object.entries(referenceData).map(([k, v]) => `${k}: ${Array.isArray(v) ? v.length : 'not array'}`)
    });
  }, [referenceData]);
  
  const handleEditorDidMount = (editor, monaco) => {
    console.log('🎯 Editor mounted, setting up autocomplete...');
    editorRef.current = editor;
    setIsEditorReady(true);
    
    // Fix accessibility issue by setting textarea attributes
    const textarea = editor.getDomNode().querySelector('textarea');
    if (textarea) {
      textarea.setAttribute('id', 'python-rule-editor-textarea');
      textarea.setAttribute('name', 'python-rule-editor-textarea');
      console.log('✅ Fixed textarea accessibility attributes');
    }
    
    // Configure Monaco Editor
    monaco.editor.defineTheme('python-dark', {
      base: 'vs-dark',
      inherit: true,
      rules: [
        { token: 'keyword', foreground: '569cd6' },
        { token: 'string', foreground: 'ce9178' },
        { token: 'number', foreground: 'b5cea8' },
        { token: 'comment', foreground: '6a9955' }
      ],
      colors: {}
    });

    // Ensure python language is available
    console.log('🔧 Setting up python language...');
    if (!monaco.languages.getLanguages().find(lang => lang.id === 'python')) {
      console.log('⚠️ Python language not found, registering it...');
      monaco.languages.register({ id: 'python' });
    }

    // Register completion provider with better configuration
    const completionProvider = {
      provideCompletionItems: (model, position) => {
        console.log('🔍 Autocomplete triggered:', { 
          word: model.getWordUntilPosition(position),
          position,
          referenceDataKeys: Object.keys(referenceData),
          referenceDataLengths: Object.entries(referenceData).map(([k, v]) => `${k}: ${Array.isArray(v) ? v.length : 'not array'}`)
        });
        
        const suggestions = [];
        
        // Get the word being typed
        const word = model.getWordUntilPosition(position);
        const range = {
          startLineNumber: position.lineNumber,
          endLineNumber: position.lineNumber,
          startColumn: word.startColumn,
          endColumn: word.endColumn
        };

        // Get the line content and context
        const lineContent = model.getLineContent(position.lineNumber);
        const beforeCursor = lineContent.substring(0, position.column - 1);
        const afterCursor = lineContent.substring(position.column - 1);

        console.log('📝 Context:', { 
          word: word.word, 
          beforeCursor: beforeCursor.substring(Math.max(0, beforeCursor.length - 50)),
          afterCursor: afterCursor.substring(0, 50)
        });

        // ALWAYS provide some suggestions for testing
        console.log('🧪 Adding test suggestions...');
        suggestions.push({
          label: 'TEST-SUGGESTION',
          kind: monaco.languages.CompletionItemKind.Text,
          detail: 'Test suggestion',
          documentation: 'This is a test suggestion to verify autocomplete is working',
          insertText: 'TEST-SUGGESTION',
          range: range,
          sortText: '0TEST-SUGGESTION'
        });

        // Always provide suggestions when typing (word-based suggestions)
        if (word.word.length > 0) {
          // Add all reference data as suggestions
          Object.entries(referenceData).forEach(([key, values]) => {
            if (Array.isArray(values)) {
              values.forEach(value => {
                if (typeof value === 'string' && value.toLowerCase().includes(word.word.toLowerCase())) {
                  suggestions.push({
                    label: value,
                    kind: monaco.languages.CompletionItemKind.Value,
                    detail: `${key.charAt(0).toUpperCase() + key.slice(1).replace(/([A-Z])/g, ' $1')}: ${value}`,
                    documentation: `Reference data value for ${key}`,
                    insertText: `"${value}"`,
                    range: range,
                    sortText: `1${value}` // Ensure these appear first
                  });
                }
              });
            }
          });
        }

        // Context-aware suggestions based on what's being typed
        const contextPatterns = [
          { pattern: /symbol|Symbol/, data: referenceData.symbols, label: 'Symbol' },
          { pattern: /client|Client/, data: referenceData.clients, label: 'Client' },
          { pattern: /market|Market/, data: referenceData.markets, label: 'Market' },
          { pattern: /currency|Currency/, data: referenceData.currencies, label: 'Currency' },
          { pattern: /riskLevel|RiskLevel/, data: referenceData.riskLevels, label: 'Risk Level' },
          { pattern: /side|Side/, data: referenceData.tradeSides, label: 'Trade Side' },
          { pattern: /counterparty|Counterparty/, data: referenceData.counterparties, label: 'Counterparty' }
        ];

        contextPatterns.forEach(({ pattern, data, label }) => {
          if (pattern.test(beforeCursor) && Array.isArray(data)) {
            console.log(`🎯 Context match for ${label}:`, data);
            data.forEach(item => {
              suggestions.push({
                label: item,
                kind: monaco.languages.CompletionItemKind.Value,
                detail: `${label}: ${item}`,
                documentation: `${label} identifier: ${item}`,
                insertText: `"${item}"`,
                range: range,
                sortText: `2${item}` // Context-aware suggestions appear second
              });
            });
          }
        });

        // Static property suggestions (always available)
        const staticCompletions = [
          // Python-style property access
          { label: 'rawTrade.tradeId', detail: 'String', documentation: 'Raw trade ID' },
          { label: 'rawTrade.symbol', detail: 'String', documentation: 'Raw trade symbol' },
          { label: 'rawTrade.quantity', detail: 'Integer', documentation: 'Raw trade quantity' },
          { label: 'rawTrade.price', detail: 'BigDecimal', documentation: 'Raw trade price' },
          { label: 'rawTrade.side', detail: 'String', documentation: 'Raw trade side' },
          { label: 'rawTrade.client', detail: 'String', documentation: 'Raw trade client' },
          { label: 'rawTrade.counterparty', detail: 'String', documentation: 'Raw trade counterparty' },
          { label: 'rawTrade.market', detail: 'String', documentation: 'Raw trade market' },
          
          // Current blotter properties
          { label: 'currentBlotter.blotterId', detail: 'String', documentation: 'Unique blotter identifier' },
          { label: 'currentBlotter.symbol', detail: 'String', documentation: 'Trading symbol' },
          { label: 'currentBlotter.quantity', detail: 'BigDecimal', documentation: 'Trade quantity' },
          { label: 'currentBlotter.price', detail: 'BigDecimal', documentation: 'Trade price' },
          { label: 'currentBlotter.side', detail: 'String', documentation: 'Trade side (BUY/SELL)' },
          { label: 'currentBlotter.client', detail: 'String', documentation: 'Client identifier' },
          { label: 'currentBlotter.counterparty', detail: 'String', documentation: 'Counterparty identifier' },
          { label: 'currentBlotter.market', detail: 'String', documentation: 'Market identifier' },
          { label: 'currentBlotter.spread', detail: 'BigDecimal', documentation: 'Applied spread' },
          { label: 'currentBlotter.fee', detail: 'BigDecimal', documentation: 'Applied fee' },
          { label: 'currentBlotter.notional', detail: 'BigDecimal', documentation: 'Trade notional value' },
          { label: 'currentBlotter.currency', detail: 'String', documentation: 'Trade currency' },
          { label: 'currentBlotter.riskLevel', detail: 'String', documentation: 'Risk level' },
          
          // Context variables
          { label: 'rawTrade', detail: 'RawTradeMessage', documentation: 'Raw trade message' },
          { label: 'currentBlotter', detail: 'EnrichedSwapBlotter', documentation: 'Current enriched blotter' },
          { label: 'log', detail: 'Logger', documentation: 'Logging utility' },
          { label: 'config', detail: 'Dict', documentation: 'Rule configuration' },
          { label: 'parameters', detail: 'Dict', documentation: 'Rule parameters' },
          { label: 'Math', detail: 'Math', documentation: 'Mathematical functions' },
          { label: 'BigDecimal', detail: 'BigDecimal', documentation: 'BigDecimal class' }
        ];

        staticCompletions.forEach(item => {
          if (word.word.length === 0 || item.label.toLowerCase().includes(word.word.toLowerCase())) {
            suggestions.push({
              label: item.label,
              kind: monaco.languages.CompletionItemKind.Field,
              detail: item.detail,
              documentation: item.documentation,
              insertText: item.label,
              range: range,
              sortText: `3${item.label}` // Static completions appear third
            });
          }
        });

        // Code snippets
        const snippets = [
          {
            label: 'if-client',
            insertText: [
              'if rawTrade.client == "${1:clientName}":',
              '    ${2:# your logic here}',
              '    pass'
            ].join('\n'),
            documentation: 'If statement for client condition',
            kind: monaco.languages.CompletionItemKind.Snippet
          },
          {
            label: 'if-symbol',
            insertText: [
              'if rawTrade.symbol == "${1:symbolName}":',
              '    ${2:# your logic here}',
              '    pass'
            ].join('\n'),
            documentation: 'If statement for symbol condition',
            kind: monaco.languages.CompletionItemKind.Snippet
          },
          {
            label: 'set-spread',
            insertText: 'currentBlotter.spread = BigDecimal("${1:0.001}")',
            documentation: 'Set spread value',
            kind: monaco.languages.CompletionItemKind.Snippet
          },
          {
            label: 'set-fee',
            insertText: 'currentBlotter.fee = BigDecimal("${1:0.001}")',
            documentation: 'Set fee value',
            kind: monaco.languages.CompletionItemKind.Snippet
          },
          {
            label: 'log-info',
            insertText: 'log.info("${1:message}", ${2:variable})',
            documentation: 'Log info message',
            kind: monaco.languages.CompletionItemKind.Snippet
          },
          {
            label: 'return-result',
            insertText: [
              'return {',
              '    "${1:key}": ${2:value},',
              '    "success": True',
              '}'
            ].join('\n'),
            documentation: 'Return result dict',
            kind: monaco.languages.CompletionItemKind.Snippet
          }
        ];

        snippets.forEach(item => {
          if (word.word.length === 0 || item.label.toLowerCase().includes(word.word.toLowerCase())) {
            suggestions.push({
              label: item.label,
              kind: monaco.languages.CompletionItemKind.Snippet,
              insertText: item.insertText,
              documentation: item.documentation,
              range: range,
              sortText: `4${item.label}` // Snippets appear last
            });
          }
        });

        console.log('💡 Generated suggestions:', suggestions.length, 'suggestions');
        console.log('📋 Suggestions:', suggestions.map(s => s.label));
        return { suggestions: suggestions };
      },
      triggerCharacters: ['.', '"', "'", ' ', '(', '=', '>', '<', '!', '&', '|', ':', ',', ';', '{', '[']
    };

    // Register the completion provider
    console.log('🔧 Registering completion provider for python...');
    const disposable = monaco.languages.registerCompletionItemProvider('python', completionProvider);
    console.log('✅ Completion provider registered:', disposable);

    // Configure editor options for better autocomplete
    editor.updateOptions({
      quickSuggestions: {
        other: true,
        comments: false,
        strings: true
      },
      suggestOnTriggerCharacters: true,
      wordBasedSuggestions: true,
      parameterHints: {
        enabled: true
      }
    });

    console.log('✅ Editor autocomplete configuration complete');
  };

  const handleEditorChange = (value) => {
    onChange(value);
  };

  const testAutocomplete = () => {
    if (editorRef.current) {
      console.log('🧪 Manually triggering autocomplete...');
      editorRef.current.trigger('keyboard', 'editor.action.triggerSuggest', {});
    }
  };

  return (
    <Box className="python-editor">
      <Box sx={{ mb: 2, display: 'flex', gap: 2, alignItems: 'center' }}>
        <Typography variant="subtitle2" color="text.secondary">
          Test Autocomplete:
        </Typography>
        <Button 
          size="small" 
          variant="outlined" 
          onClick={testAutocomplete}
          sx={{ fontSize: '12px' }}
        >
          Trigger Suggestions
        </Button>
      </Box>
      <Editor
        height="400px"
        language="python"
        theme={theme}
        value={value}
        onChange={handleEditorChange}
        onMount={handleEditorDidMount}
        options={{
          automaticLayout: true,
          minimap: { enabled: false },
          fontSize: 14,
          lineNumbers: 'on',
          roundedSelection: false,
          scrollBeyondLastLine: false,
          readOnly: false,
          cursorStyle: 'line',
          suggestOnTriggerCharacters: true,
          quickSuggestions: {
            other: true,
            comments: false,
            strings: true
          },
          wordBasedSuggestions: true,
          parameterHints: {
            enabled: true
          },
          tabSize: 2,
          insertSpaces: true,
          wordWrap: 'on',
          // Enhanced autocomplete settings
          acceptSuggestionOnCommitCharacter: true,
          acceptSuggestionOnEnter: 'on',
          suggest: {
            insertMode: 'replace',
            showWords: true,
            showSnippets: true,
            showClasses: true,
            showFunctions: true,
            showVariables: true,
            showConstants: true,
            showEnums: true,
            showEnumsMembers: true,
            showKeywords: true,
            showWords: true,
            showColors: true,
            showFiles: true,
            showReferences: true,
            showFolders: true,
            showTypeParameters: true,
            showUnits: true,
            showValues: true,
            showConstants: true,
            showEnums: true,
            showEnumsMembers: true,
            showKeywords: true,
            showWords: true,
            showColors: true,
            showFiles: true,
            showReferences: true,
            showFolders: true,
            showTypeParameters: true,
            showUnits: true,
            showValues: true
          }
        }}
        // Add accessibility attributes
        ariaLabel="Python Rule Editor"
        ariaRequired={false}
        id="python-rule-editor"
        name="python-rule-editor"
      />
      <Box className="editor-help">
        <Typography variant="subtitle2" gutterBottom>
          Available Reference Data:
        </Typography>
        <Box className="reference-data-summary">
          <span>Symbols: {referenceData.symbols?.length || 0}</span>
          <span>Clients: {referenceData.clients?.length || 0}</span>
          <span>Markets: {referenceData.markets?.length || 0}</span>
          <span>Currencies: {referenceData.currencies?.length || 0}</span>
        </Box>
      </Box>
    </Box>
  );
};

export default PythonRuleEditor; 