import React, { useState, useEffect } from 'react';
import { 
  Box, 
  Paper, 
  Typography, 
  Button, 
  Alert, 
  CircularProgress,
  Grid,
  Chip,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Switch,
  FormControlLabel,
  Divider,
  Card,
  CardContent,
  CardActions,
  Badge
} from '@mui/material';
import { 
  PlayArrow, 
  Save, 
  Refresh, 
  Add, 
  Edit, 
  Delete, 
  Visibility,
  CheckCircle,
  Error,
  Warning,
  Info
} from '@mui/icons-material';
import PythonRuleEditor from './PythonRuleEditor';
import axios from 'axios';

const RuleBuilder = () => {
  // State for rule list
  const [rules, setRules] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // State for rule editing
  const [selectedRule, setSelectedRule] = useState(null);
  const [editDialogOpen, setEditDialogOpen] = useState(false);
  const [isNewRule, setIsNewRule] = useState(false);
  const [editForm, setEditForm] = useState({
    ruleId: '',
    ruleName: '',
    ruleType: 'ENRICHMENT',
    ruleEngine: 'PYTHON',
    ruleScript: '',
    description: '',
    economicImpact: '',
    isEconomic: true,
    priority: 1,
    status: 'DRAFT',
    category: 'SPREAD',
    enabled: true,
    version: '1.0',
    riskLevel: 'LOW',
    approvalRequired: false,
    approvalLevel: 'TRADER',
    allowedUserGroups: '',
    restrictedUserGroups: '',
    ruleConfig: '{}',
    conditions: '{}',
    parameters: '{}',
    tags: '',
    metadata: '{}',
    effectiveFrom: null,
    effectiveTo: null
  });

  // State for reference data
  const [referenceData, setReferenceData] = useState({});
  const [testResult, setTestResult] = useState(null);

  // Fetch rules and reference data on component mount
  useEffect(() => {
    fetchRules();
    fetchReferenceData();
  }, []);

  const fetchRules = async () => {
    try {
      setLoading(true);
      console.log('🔄 Fetching rules from API...');
      const response = await axios.get('/api/v1/enrichment-rules');
      console.log('✅ Rules API response:', response.data);
      setRules(response.data.rules || []);
      setError(null);
    } catch (err) {
      console.error('❌ Failed to fetch rules:', err);
      setError('Failed to load rules. Using sample data.');
      setRules([
        {
          ruleId: 'SPREAD-XYZ-001',
          ruleName: 'XYZ Client Spread Rule',
          ruleType: 'ENRICHMENT',
          ruleEngine: 'PYTHON',
          isEconomic: true,
          priority: 1,
          status: 'ACTIVE',
          category: 'SPREAD',
          enabled: true,
          version: '1.0',
          createdAt: '2024-01-15T10:00:00Z'
        },
        {
          ruleId: 'FEE-US-MARKET-001',
          ruleName: 'US Market Fee Rule',
          ruleType: 'ENRICHMENT',
          ruleEngine: 'PYTHON',
          isEconomic: true,
          priority: 2,
          status: 'ACTIVE',
          category: 'FEE',
          enabled: true,
          version: '1.0',
          createdAt: '2024-01-15T11:00:00Z'
        }
      ]);
    } finally {
      setLoading(false);
    }
  };

  const fetchReferenceData = async () => {
    try {
      console.log('🔄 Fetching reference data...');
      const response = await axios.get('/api/v1/reference-data/all');
      console.log('✅ Reference data fetched:', response.data);
      setReferenceData(response.data);
    } catch (err) {
      console.error('❌ Failed to fetch reference data:', err);
      // Set fallback data
      const fallbackData = {
        symbols: ["AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "META", "NVDA", "NFLX", "ADBE", "CRM"],
        clients: ["XYZ", "ABC", "DEF", "GHI", "JKL", "MNO", "PQR", "STU", "VWX", "YZA"],
        markets: ["US", "EU", "UK", "JP", "AU", "CA", "CH", "SG", "HK", "IN"],
        currencies: ["USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "SGD", "HKD", "INR"],
        counterparties: ["CP001", "CP002", "CP003", "CP004", "CP005", "CP006", "CP007", "CP008", "CP009", "CP010"],
        riskLevels: ["LOW", "MEDIUM", "HIGH", "CRITICAL"],
        tradeSides: ["BUY", "SELL"]
      };
      console.log('🔄 Using fallback data:', fallbackData);
      setReferenceData(fallbackData);
    }
  };

  const handleCreateNewRule = () => {
    setIsNewRule(true);
    setSelectedRule(null);
    setEditForm({
      ruleId: '',
      ruleName: '',
      ruleType: 'ENRICHMENT',
      ruleEngine: 'PYTHON',
      ruleScript: `# Example Python rule with dynamic autocomplete
if rawTrade.client == "XYZ":
    currentBlotter.spread = BigDecimal("0.003")
    log.info("Applied XYZ spread: {}", currentBlotter.spread)

return {
    "spread": currentBlotter.spread,
    "success": True
}`,
      description: '',
      economicImpact: '',
      isEconomic: true,
      priority: 1,
      status: 'DRAFT',
      category: 'SPREAD',
      enabled: true,
      version: '1.0',
      riskLevel: 'LOW',
      approvalRequired: false,
      approvalLevel: 'TRADER',
      allowedUserGroups: '',
      restrictedUserGroups: '',
      ruleConfig: '{}',
      conditions: '{}',
      parameters: '{}',
      tags: '',
      metadata: '{}',
      effectiveFrom: null,
      effectiveTo: null
    });
    setEditDialogOpen(true);
  };

  const handleEditRule = (rule) => {
    setIsNewRule(false);
    setSelectedRule(rule);
    setEditForm({
      ruleId: rule.ruleId,
      ruleName: rule.ruleName,
      ruleType: rule.ruleType || 'ENRICHMENT',
      ruleEngine: rule.ruleEngine || 'PYTHON',
      ruleScript: rule.ruleScript || '',
      description: rule.description || '',
      economicImpact: rule.economicImpact || '',
      isEconomic: rule.isEconomic !== false,
      priority: rule.priority || 1,
      status: rule.status || 'DRAFT',
      category: rule.category || 'SPREAD',
      enabled: rule.enabled !== false,
      version: rule.version || '1.0',
      riskLevel: rule.riskLevel || 'LOW',
      approvalRequired: rule.approvalRequired || false,
      approvalLevel: rule.approvalLevel || 'TRADER',
      allowedUserGroups: rule.allowedUserGroups || '',
      restrictedUserGroups: rule.restrictedUserGroups || '',
      ruleConfig: rule.ruleConfig || '{}',
      conditions: rule.conditions || '{}',
      parameters: rule.parameters || '{}',
      tags: rule.tags || '',
      metadata: rule.metadata || '{}',
      effectiveFrom: rule.effectiveFrom || null,
      effectiveTo: rule.effectiveTo || null
    });
    setEditDialogOpen(true);
  };

  const handleSaveRule = async () => {
    try {
      console.log('💾 Saving rule:', editForm);
      if (isNewRule) {
        console.log('📝 Creating new rule...');
        await axios.post('/api/v1/enrichment-rules', editForm);
        console.log('✅ Rule created successfully');
      } else {
        console.log('🔄 Updating existing rule:', editForm.ruleId);
        await axios.put(`/api/v1/enrichment-rules/${editForm.ruleId}`, editForm);
        console.log('✅ Rule updated successfully');
      }
      
      setEditDialogOpen(false);
      console.log('🔄 Refreshing rules list...');
      fetchRules(); // Refresh the list
      alert(isNewRule ? 'Rule created successfully!' : 'Rule updated successfully!');
    } catch (err) {
      console.error('❌ Failed to save rule:', err);
      alert('Failed to save rule: ' + (err.response?.data || err.message));
    }
  };

  const handleDeleteRule = async (ruleId) => {
    if (window.confirm('Are you sure you want to delete this rule?')) {
      try {
        await axios.delete(`/api/v1/enrichment-rules/${ruleId}`);
        fetchRules(); // Refresh the list
        alert('Rule deleted successfully!');
      } catch (err) {
        alert('Failed to delete rule: ' + (err.response?.data || err.message));
      }
    }
  };

  const handleTestRule = async () => {
    try {
      setTestResult(null);
      const response = await axios.post('/api/v1/trades/enrich/test-rule/DEBUG-TEST-001', {
        tradeId: "TEST-001",
        symbol: "AAPL",
        quantity: 100,
        price: 150.50,
        side: "BUY",
        tradeDate: "2024-01-15",
        client: "XYZ",
        counterparty: "CP001",
        market: "US"
      });
      setTestResult({ success: true, data: response.data });
    } catch (err) {
      setTestResult({ success: false, error: err.response?.data || err.message });
    }
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case 'ACTIVE':
        return <CheckCircle color="success" />;
      case 'DRAFT':
        return <Info color="info" />;
      case 'PENDING_APPROVAL':
        return <Warning color="warning" />;
      case 'INACTIVE':
        return <Error color="error" />;
      default:
        return <Info color="info" />;
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'ACTIVE':
        return 'success';
      case 'DRAFT':
        return 'info';
      case 'PENDING_APPROVAL':
        return 'warning';
      case 'INACTIVE':
        return 'error';
      default:
        return 'default';
    }
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <div>
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      <Grid container spacing={3}>
        {/* Rule List Panel */}
        <Grid item xs={12} md={4}>
          <Paper elevation={3} sx={{ p: 3, height: 'fit-content' }}>
            <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
              <Typography variant="h6">
                Rules ({rules.length})
              </Typography>
              <Button
                variant="contained"
                startIcon={<Add />}
                onClick={handleCreateNewRule}
                size="small"
              >
                New Rule
              </Button>
            </Box>

            <List sx={{ maxHeight: 600, overflow: 'auto' }}>
              {rules.map((rule) => (
                <Card key={rule.ruleId} sx={{ mb: 2 }}>
                  <CardContent sx={{ py: 2, px: 2 }}>
                    <Box display="flex" alignItems="center" mb={1}>
                      {getStatusIcon(rule.status)}
                      <Typography variant="subtitle2" sx={{ ml: 1, flexGrow: 1 }}>
                        {rule.ruleName}
                      </Typography>
                      <Chip 
                        label={rule.status} 
                        size="small" 
                        color={getStatusColor(rule.status)}
                        variant="outlined"
                      />
                    </Box>
                    
                    <Typography variant="body2" color="text.secondary" gutterBottom>
                      {rule.ruleId}
                    </Typography>
                    
                    <Box display="flex" gap={1} mb={1}>
                      <Chip label={rule.category} size="small" />
                      <Chip 
                        label={rule.isEconomic ? 'Economic' : 'Non-Economic'} 
                        size="small" 
                        variant="outlined"
                      />
                      <Chip label={`P${rule.priority}`} size="small" variant="outlined" />
                    </Box>

                    <Typography variant="caption" color="text.secondary">
                      Created: {new Date(rule.createdAt).toLocaleDateString()}
                    </Typography>
                  </CardContent>
                  
                  <CardActions sx={{ py: 0, px: 2, pb: 1 }}>
                    <Button
                      size="small"
                      startIcon={<Edit />}
                      onClick={() => handleEditRule(rule)}
                    >
                      Edit
                    </Button>
                    <Button
                      size="small"
                      startIcon={<Visibility />}
                      onClick={() => handleEditRule(rule)}
                    >
                      View
                    </Button>
                    <IconButton
                      size="small"
                      color="error"
                      onClick={() => handleDeleteRule(rule.ruleId)}
                    >
                      <Delete />
                    </IconButton>
                  </CardActions>
                </Card>
              ))}
              
              {rules.length === 0 && (
                <Typography variant="body2" color="text.secondary" textAlign="center" py={4}>
                  No rules found. Create your first rule!
                </Typography>
              )}
            </List>
          </Paper>
        </Grid>

        {/* Rule Editor Panel */}
        <Grid item xs={12} md={8}>
          <Paper elevation={3} sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              {selectedRule ? `Editing: ${selectedRule.ruleName}` : 'Create New Rule'}
            </Typography>
            
            {selectedRule ? (
              <Box>
                <Typography variant="body2" color="text.secondary" mb={2}>
                  Rule ID: {selectedRule.ruleId} | Status: {selectedRule.status} | Priority: {selectedRule.priority}
                </Typography>
                
                <PythonRuleEditor 
                  value={selectedRule.ruleScript || ''}
                  onChange={(value) => {
                    if (selectedRule) {
                      setSelectedRule({ ...selectedRule, ruleScript: value });
                    }
                  }}
                  referenceData={referenceData}
                  theme="vs-dark"
                />

                <Box sx={{ mt: 2, display: 'flex', gap: 2 }}>
                  <Button 
                    variant="contained" 
                    startIcon={<PlayArrow />}
                    onClick={handleTestRule}
                  >
                    Test Rule
                  </Button>
                  <Button 
                    variant="outlined" 
                    startIcon={<Edit />}
                    onClick={() => handleEditRule(selectedRule)}
                  >
                    Edit Properties
                  </Button>
                  <Button 
                    variant="outlined" 
                    startIcon={<Refresh />}
                    onClick={fetchReferenceData}
                  >
                    Refresh Data
                  </Button>
                </Box>

                {testResult && (
                  <Box sx={{ mt: 2 }}>
                    {testResult.success ? (
                      <Alert severity="success">
                        Rule executed successfully!
                        <pre style={{ marginTop: 8, fontSize: '12px' }}>
                          {JSON.stringify(testResult.data, null, 2)}
                        </pre>
                      </Alert>
                    ) : (
                      <Alert severity="error">
                        Rule execution failed: {testResult.error}
                      </Alert>
                    )}
                  </Box>
                )}
              </Box>
            ) : (
              <Box textAlign="center" py={8}>
                <Typography variant="h6" color="text.secondary" gutterBottom>
                  Select a rule from the list to edit
                </Typography>
                <Typography variant="body2" color="text.secondary" mb={3}>
                  Or create a new rule to get started
                </Typography>
                <Button
                  variant="contained"
                  startIcon={<Add />}
                  onClick={handleCreateNewRule}
                >
                  Create New Rule
                </Button>
              </Box>
            )}
          </Paper>
        </Grid>
      </Grid>

      {/* Edit Rule Dialog */}
      <Dialog 
        open={editDialogOpen} 
        onClose={() => setEditDialogOpen(false)}
        maxWidth="md"
        fullWidth
      >
        <DialogTitle>
          {isNewRule ? 'Create New Rule' : 'Edit Rule'}
        </DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Rule ID"
                value={editForm.ruleId}
                onChange={(e) => setEditForm({ ...editForm, ruleId: e.target.value })}
                disabled={!isNewRule}
                margin="normal"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Rule Name"
                value={editForm.ruleName}
                onChange={(e) => setEditForm({ ...editForm, ruleName: e.target.value })}
                margin="normal"
              />
            </Grid>
            <Grid item xs={12} md={4}>
              <FormControl fullWidth margin="normal">
                <InputLabel>Category</InputLabel>
                <Select
                  value={editForm.category}
                  onChange={(e) => setEditForm({ ...editForm, category: e.target.value })}
                  label="Category"
                >
                  <MenuItem value="SPREAD">Spread</MenuItem>
                  <MenuItem value="FEE">Fee</MenuItem>
                  <MenuItem value="SCHEDULE">Schedule</MenuItem>
                  <MenuItem value="RISK">Risk</MenuItem>
                  <MenuItem value="CURRENCY">Currency</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} md={4}>
              <FormControl fullWidth margin="normal">
                <InputLabel>Status</InputLabel>
                <Select
                  value={editForm.status}
                  onChange={(e) => setEditForm({ ...editForm, status: e.target.value })}
                  label="Status"
                >
                  <MenuItem value="DRAFT">Draft</MenuItem>
                  <MenuItem value="PENDING_APPROVAL">Pending Approval</MenuItem>
                  <MenuItem value="ACTIVE">Active</MenuItem>
                  <MenuItem value="INACTIVE">Inactive</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} md={4}>
              <TextField
                fullWidth
                label="Priority"
                type="number"
                value={editForm.priority}
                onChange={(e) => setEditForm({ ...editForm, priority: parseInt(e.target.value) })}
                margin="normal"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Description"
                value={editForm.description}
                onChange={(e) => setEditForm({ ...editForm, description: e.target.value })}
                margin="normal"
                multiline
                rows={2}
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Economic Impact"
                value={editForm.economicImpact}
                onChange={(e) => setEditForm({ ...editForm, economicImpact: e.target.value })}
                margin="normal"
              />
            </Grid>
            <Grid item xs={12} md={4}>
              <FormControl fullWidth margin="normal">
                <InputLabel>Risk Level</InputLabel>
                <Select
                  value={editForm.riskLevel}
                  onChange={(e) => setEditForm({ ...editForm, riskLevel: e.target.value })}
                  label="Risk Level"
                >
                  <MenuItem value="LOW">Low</MenuItem>
                  <MenuItem value="MEDIUM">Medium</MenuItem>
                  <MenuItem value="HIGH">High</MenuItem>
                  <MenuItem value="CRITICAL">Critical</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} md={4}>
              <FormControl fullWidth margin="normal">
                <InputLabel>Approval Level</InputLabel>
                <Select
                  value={editForm.approvalLevel}
                  onChange={(e) => setEditForm({ ...editForm, approvalLevel: e.target.value })}
                  label="Approval Level"
                >
                  <MenuItem value="TRADER">Trader</MenuItem>
                  <MenuItem value="SUPERVISOR">Supervisor</MenuItem>
                  <MenuItem value="MANAGER">Manager</MenuItem>
                  <MenuItem value="DIRECTOR">Director</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} md={4}>
              <FormControlLabel
                control={
                  <Switch
                    checked={editForm.approvalRequired}
                    onChange={(e) => setEditForm({ ...editForm, approvalRequired: e.target.checked })}
                  />
                }
                label="Approval Required"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Allowed User Groups"
                value={editForm.allowedUserGroups}
                onChange={(e) => setEditForm({ ...editForm, allowedUserGroups: e.target.value })}
                margin="normal"
                placeholder="TRADING_DESK,COMPLIANCE"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Restricted User Groups"
                value={editForm.restrictedUserGroups}
                onChange={(e) => setEditForm({ ...editForm, restrictedUserGroups: e.target.value })}
                margin="normal"
                placeholder="RISK_MANAGEMENT"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Tags"
                value={editForm.tags}
                onChange={(e) => setEditForm({ ...editForm, tags: e.target.value })}
                margin="normal"
                placeholder="spread,client-specific,high-priority"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Version"
                value={editForm.version}
                onChange={(e) => setEditForm({ ...editForm, version: e.target.value })}
                margin="normal"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Rule Config (JSON)"
                value={editForm.ruleConfig}
                onChange={(e) => setEditForm({ ...editForm, ruleConfig: e.target.value })}
                margin="normal"
                multiline
                rows={3}
                placeholder='{"defaultSpread": 0.001, "maxSpread": 0.01}'
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Conditions (JSON)"
                value={editForm.conditions}
                onChange={(e) => setEditForm({ ...editForm, conditions: e.target.value })}
                margin="normal"
                multiline
                rows={3}
                placeholder='{"client": ["XYZ", "ABC"], "market": ["US"]}'
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Parameters (JSON)"
                value={editForm.parameters}
                onChange={(e) => setEditForm({ ...editForm, parameters: e.target.value })}
                margin="normal"
                multiline
                rows={3}
                placeholder='{"spreadMultiplier": 1.0, "feeRate": 0.001}'
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Metadata (JSON)"
                value={editForm.metadata}
                onChange={(e) => setEditForm({ ...editForm, metadata: e.target.value })}
                margin="normal"
                multiline
                rows={3}
                placeholder='{"source": "manual", "test": true}'
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <FormControlLabel
                control={
                  <Switch
                    checked={editForm.isEconomic}
                    onChange={(e) => setEditForm({ ...editForm, isEconomic: e.target.checked })}
                  />
                }
                label="Economic Rule"
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <FormControlLabel
                control={
                  <Switch
                    checked={editForm.enabled}
                    onChange={(e) => setEditForm({ ...editForm, enabled: e.target.checked })}
                  />
                }
                label="Enabled"
              />
            </Grid>
            <Grid item xs={12}>
              <Typography variant="subtitle2" gutterBottom>
                Rule Script
              </Typography>
              <PythonRuleEditor 
                value={editForm.ruleScript}
                onChange={(value) => setEditForm({ ...editForm, ruleScript: value })}
                referenceData={referenceData}
                theme="vs-dark"
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setEditDialogOpen(false)}>
            Cancel
          </Button>
          <Button onClick={handleSaveRule} variant="contained">
            {isNewRule ? 'Create' : 'Update'}
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default RuleBuilder; 