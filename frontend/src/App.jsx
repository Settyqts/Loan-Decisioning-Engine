import { useState } from "react";
import "./App.css";
import { apiRequest } from "./services/api";

const initialForm = {
  applicantName: "",
  loanType: "PERSONAL",
  monthlyIncome: "",
  existingMonthlyEMI: "0",
  creditScore: "",
  requestedLoanAmount: "",
  tenureMonths: "36",
  annualInterestRate: "12"
};

function App() {
  const [activePage, setActivePage] = useState("Dashboard");
  const [form, setForm] = useState(initialForm);
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState("");
  const [applicationId, setApplicationId] = useState("1");

  const [username, setUsername] = useState("lde_api_user");
  const [password, setPassword] = useState("");
  const [apiConnected, setApiConnected] = useState(false);
  const [apiMessage, setApiMessage] = useState("");
  const [loading, setLoading] = useState(false);

  const [decision, setDecision] = useState(null);
  const [workflowStarted, setWorkflowStarted] = useState(false);
  const [approvalDecision, setApprovalDecision] = useState("APPROVE");
  const [approverUsername, setApproverUsername] = useState("credit.officer");
  const [approverRole, setApproverRole] = useState("CREDIT_OFFICER");
  const [comments, setComments] = useState("");
  const [workflowHistory, setWorkflowHistory] = useState([]);

  const [schedule, setSchedule] = useState([]);
  const [selectedInstallment, setSelectedInstallment] = useState("1");
  const [paymentAmount, setPaymentAmount] = useState("");
  const [paidBy, setPaidBy] = useState("test_user");
  const [paymentMessage, setPaymentMessage] = useState("");

  const pages = [
    "Dashboard",
    "Loan Applications",
    "Decision Engine",
    "Approval Workflow",
    "Repayment Schedule",
    "Payment Tracking",
    "Audit Trail"
  ];

  const request = (path, options = {}) =>
    apiRequest(path, {
      username,
      password,
      ...options
    });

  const validApplicationId = () => {
    const id = Number(applicationId);

    if (!Number.isInteger(id) || id <= 0) {
      setError("Enter a valid loan application ID.");
      return false;
    }

    if (!apiConnected) {
      setError("Connect to the backend first.");
      return false;
    }

    return true;
  };

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
    setError("");
    setSubmitted(false);
  };

  const validateForm = () => {
    if (!form.applicantName.trim()) return "Please enter applicant name.";
    if (Number(form.monthlyIncome) <= 0) return "Monthly income must be greater than zero.";
    if (Number(form.existingMonthlyEMI) < 0) return "Existing EMI cannot be negative.";
    if (Number(form.creditScore) < 300 || Number(form.creditScore) > 900) return "Credit score must be between 300 and 900.";
    if (Number(form.requestedLoanAmount) <= 0) return "Requested loan amount must be greater than zero.";
    if (Number(form.tenureMonths) <= 0 || !Number.isInteger(Number(form.tenureMonths))) return "Enter a valid tenure in months.";
    if (Number(form.annualInterestRate) < 0 || Number(form.annualInterestRate) > 100) return "Enter a valid annual interest rate.";
    return "";
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const validationError = validateForm();

    if (validationError) {
      setError(validationError);
      return;
    }

    setSubmitted(true);
    setError("");
  };

  const connectBackend = async (e) => {
    e.preventDefault();
    setLoading(true);
    setApiMessage("");
    setApiConnected(false);

    try {
      await apiRequest("/api/approvals/1", { username, password });
      setApiConnected(true);
      setApiMessage("Backend connected successfully. Authentication verified.");
    } catch (err) {
      setApiMessage(err.message);
      setApiConnected(false);
    } finally {
      setLoading(false);
    }
  };

  const disconnectBackend = () => {
    setPassword("");
    setApiConnected(false);
    setApiMessage("Disconnected. Credentials cleared from this page.");
    setDecision(null);
    setWorkflowHistory([]);
    setWorkflowStarted(false);
    setSchedule([]);
  };

  const evaluateApplication = async () => {
    if (!validApplicationId()) return;

    setLoading(true);
    setError("");
    setDecision(null);

    try {
      const result = await request(
        `/api/decisions/${Number(applicationId)}/evaluate`,
        { method: "POST" }
      );

      setDecision(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const loadWorkflow = async () => {
    if (!validApplicationId()) return;

    setLoading(true);
    setError("");

    try {
      const result = await request(`/api/approvals/${Number(applicationId)}`);
      const rows = Array.isArray(result) ? result : result ? [result] : [];

      setWorkflowHistory(rows);
      setWorkflowStarted(rows.length > 0);

      const pending = rows.find(
        item => item.approvalStatus === "PENDING"
      );

      if (pending) {
        setApproverRole(pending.requiredRole || "CREDIT_OFFICER");
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const startWorkflow = async () => {
    if (!validApplicationId()) return;

    setLoading(true);
    setError("");

    try {
      await request(
        `/api/approvals/${Number(applicationId)}/start`,
        { method: "POST" }
      );

      await loadWorkflow();
      setWorkflowStarted(true);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const submitApproval = async () => {
    if (!validApplicationId()) return;

    if (!approverUsername.trim()) {
      setError("Enter approver username.");
      return;
    }

    if (!comments.trim()) {
      setError("Enter approval comments.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      await request(
        `/api/approvals/${Number(applicationId)}/action`,
        {
          method: "POST",
          body: {
            approverUsername,
            approverRole,
            decision: approvalDecision,
            comments
          }
        }
      );

      setComments("");
      await loadWorkflow();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const loadRepaymentSchedule = async () => {
    if (!validApplicationId()) return;

    setLoading(true);
    setError("");
    setPaymentMessage("");

    try {
      const result = await request(
        `/api/repayments/${Number(applicationId)}`
      );

      const rows = Array.isArray(result) ? result : [];

      setSchedule(rows);

      if (rows.length > 0) {
        setSelectedInstallment(String(rows[0].installmentNumber));
        setPaymentAmount(String(rows[0].emiAmount));
        setPaymentMessage(
          `Loaded ${rows.length} repayment installments from the backend.`
        );
      } else {
        setPaymentMessage(
          "No repayment schedule found. Generate the schedule through the backend first."
        );
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const recordPayment = async () => {
    if (!validApplicationId()) return;

    const installment = Number(selectedInstallment);
    const row = schedule.find(
      item => Number(item.installmentNumber) === installment
    );

    if (!row) {
      setError("Select a valid installment.");
      return;
    }

    if (row.paymentStatus === "PAID") {
      setError("This installment is already paid.");
      return;
    }

    if (!paidBy.trim() || Number(paymentAmount) <= 0) {
      setError("Enter a valid payer name and payment amount.");
      return;
    }

    if (Number(paymentAmount) !== Number(row.emiAmount)) {
      setError("Payment amount must exactly match the installment EMI.");
      return;
    }

    setLoading(true);
    setError("");
    setPaymentMessage("");

    try {
      const result = await request(
        `/api/repayments/${Number(applicationId)}/${installment}/pay`,
        {
          method: "POST",
          body: {
            amount: Number(paymentAmount),
            paidBy
          }
        }
      );

      setPaymentMessage(
        `Payment recorded successfully. Installment ${result.installmentNumber}: ${result.paymentStatus}.`
      );

      await loadRepaymentSchedule();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setForm(initialForm);
    setSubmitted(false);
    setError("");
  };

  const totalPaid = schedule
    .filter(row => row.paymentStatus === "PAID")
    .reduce((sum, row) => sum + Number(row.emiAmount), 0);

  const totalPending = schedule
    .filter(row => row.paymentStatus === "PENDING")
    .reduce((sum, row) => sum + Number(row.emiAmount), 0);

  const money = value =>
    Number(value || 0).toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    });

  const ratio = value =>
    `${(Number(value || 0) * 100).toFixed(2)}%`;

  const currentPendingAction = workflowHistory.find(
    item => item.approvalStatus === "PENDING"
  );

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">L</div>
          <div>
            <div className="brand-name">LDE<span>.</span></div>
            <div className="brand-caption">LOAN DECISIONING ENGINE</div>
          </div>
        </div>

        <div className="sidebar-label">MAIN MENU</div>

        <div className="nav-group">
          <div className="nav-section">WORKSPACE</div>
          {pages.slice(0, 4).map((page, i) => (
            <button
              key={page}
              className={`nav-item ${activePage === page ? "active" : ""}`}
              onClick={() => {
                setActivePage(page);
                setError("");
              }}
            >
              <span className="nav-icon">
                {["▦", "▤", "◈", "⇄"][i]}
              </span>
              <span>{page}</span>
            </button>
          ))}
        </div>

        <div className="nav-group">
          <div className="nav-section">MANAGEMENT</div>
          {pages.slice(4).map((page, i) => (
            <button
              key={page}
              className={`nav-item ${activePage === page ? "active" : ""}`}
              onClick={() => {
                setActivePage(page);
                setError("");
              }}
            >
              <span className="nav-icon">
                {["▥", "↗", "◷"][i]}
              </span>
              <span>{page}</span>
            </button>
          ))}
        </div>

        <div className="sidebar-bottom">
          <div className="system-status">
            <span className="status-dot"></span>
            {apiConnected ? "Backend connected" : "Backend not connected"}
          </div>
          <div className="profile">
            <div className="avatar">AD</div>
            <div className="profile-info">
              <strong>Admin User</strong>
              <span>Administrator</span>
            </div>
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div className="breadcrumb">
            Workspace <span>/</span><strong>{activePage}</strong>
          </div>
          <div className="topbar-right">
            <span className="today-label">LDE MANAGEMENT PORTAL</span>
            <div className="top-avatar">AD</div>
          </div>
        </header>

        <div className="page-content">
          <div className="welcome-row">
            <div>
              <div className="eyebrow">LOAN MANAGEMENT</div>
              <h1>{activePage}</h1>
              <p className="page-subtitle">
                Manage loan applications, approvals and repayments.
              </p>
            </div>
            <button
              className="secondary-button"
              onClick={() => setActivePage("Dashboard")}
            >
              ← Back to Dashboard
            </button>
          </div>

          <div className="panel" style={{ marginBottom: "22px", padding: "20px" }}>
            <div className="form-heading">
              <div>
                <h2>Backend Authentication</h2>
                <p>Connect securely to the LDE Java API.</p>
              </div>
              <span className="step-tag">
                {apiConnected ? "CONNECTED" : "NOT CONNECTED"}
              </span>
            </div>

            <form onSubmit={connectBackend}>
              <div className="form-grid">
                <label className="field">
                  API Username
                  <input
                    value={username}
                    onChange={e => setUsername(e.target.value)}
                    required
                  />
                </label>

                <label className="field">
                  API Password
                  <input
                    type="password"
                    value={password}
                    onChange={e => {
                      setPassword(e.target.value);
                      setApiConnected(false);
                    }}
                    required
                  />
                </label>
              </div>

              <div className="form-actions">
                {apiConnected && (
                  <button
                    type="button"
                    className="secondary-button"
                    onClick={disconnectBackend}
                  >
                    Disconnect
                  </button>
                )}

                <button
                  type="submit"
                  className="primary-button"
                  disabled={loading}
                >
                  {loading ? "Connecting..." : "Test Backend Connection"}
                </button>
              </div>
            </form>

            {apiMessage && (
              <div className={apiConnected ? "success-message" : "form-error"}>
                {apiMessage}
              </div>
            )}
          </div>

          {activePage === "Loan Applications" ? (
            <div className="application-layout">
              <form className="panel loan-form" onSubmit={handleSubmit}>
                <div className="form-heading">
                  <div>
                    <h2>New Loan Application</h2>
                    <p>Enter applicant and loan details for evaluation.</p>
                  </div>
                  <span className="step-tag">STEP 01 / 02</span>
                </div>

                <div className="form-section-title">01 — APPLICANT INFORMATION</div>

                <div className="form-grid">
                  <label className="field full-field">
                    Applicant Full Name
                    <input
                      name="applicantName"
                      value={form.applicantName}
                      onChange={handleChange}
                      placeholder="Enter applicant full name"
                    />
                  </label>

                  <label className="field">
                    Loan Type
                    <select name="loanType" value={form.loanType} onChange={handleChange}>
                      <option value="PERSONAL">Personal Loan</option>
                      <option value="HOME">Home Loan</option>
                      <option value="VEHICLE">Vehicle Loan</option>
                      <option value="BUSINESS">Business Loan</option>
                      <option value="EDUCATION">Education Loan</option>
                      <option value="GOLD">Gold Loan</option>
                    </select>
                  </label>

                  <label className="field">
                    Credit Score
                    <input
                      type="number"
                      name="creditScore"
                      value={form.creditScore}
                      onChange={handleChange}
                      min="300"
                      max="900"
                    />
                  </label>
                </div>

                <div className="form-section-title">02 — FINANCIAL INFORMATION</div>

                <div className="form-grid">
                  <label className="field">
                    Monthly Income (₹)
                    <input type="number" name="monthlyIncome" value={form.monthlyIncome} onChange={handleChange} min="1" />
                  </label>

                  <label className="field">
                    Existing Monthly EMI (₹)
                    <input type="number" name="existingMonthlyEMI" value={form.existingMonthlyEMI} onChange={handleChange} min="0" />
                  </label>

                  <label className="field">
                    Requested Loan Amount (₹)
                    <input type="number" name="requestedLoanAmount" value={form.requestedLoanAmount} onChange={handleChange} min="1" />
                  </label>
                </div>

                <div className="form-section-title">03 — LOAN TERMS</div>

                <div className="form-grid">
                  <label className="field">
                    Tenure (Months)
                    <input type="number" name="tenureMonths" value={form.tenureMonths} onChange={handleChange} min="1" />
                  </label>

                  <label className="field">
                    Annual Interest Rate (%)
                    <input type="number" name="annualInterestRate" value={form.annualInterestRate} onChange={handleChange} min="0" max="100" step="0.01" />
                  </label>
                </div>

                {error && <div className="form-error">⚠ {error}</div>}

                <div className="form-actions">
                  <button type="button" className="secondary-button" onClick={resetForm}>
                    Reset Form
                  </button>
                  <button type="submit" className="primary-button">
                    Review Application →
                  </button>
                </div>
              </form>

              <aside className="application-side">
                <div className="panel guidance-card">
                  <div className="guidance-icon">◈</div>
                  <h2>Decision Engine</h2>
                  <p>Application details are validated before backend processing.</p>
                  <div className="guidance-list">
                    <span>✓ Income assessment</span>
                    <span>✓ Credit score assessment</span>
                    <span>✓ FOIR calculation</span>
                    <span>✓ Risk classification</span>
                  </div>
                </div>

                <div className="panel guidance-card">
                  <h2>Important information</h2>
                  <p>
                    This form currently validates data locally. A backend loan
                    application creation endpoint has not yet been verified.
                  </p>
                </div>
              </aside>

              {submitted && (
                <div className="panel review-card">
                  <div className="success-message">✓ Application details validated successfully.</div>
                  <h2>Application Review</h2>
                  <div className="review-grid">
                    <span>Applicant</span><strong>{form.applicantName}</strong>
                    <span>Loan Type</span><strong>{form.loanType}</strong>
                    <span>Monthly Income</span><strong>₹{Number(form.monthlyIncome).toLocaleString("en-IN")}</strong>
                    <span>Requested Amount</span><strong>₹{Number(form.requestedLoanAmount).toLocaleString("en-IN")}</strong>
                    <span>Credit Score</span><strong>{form.creditScore}</strong>
                    <span>Tenure</span><strong>{form.tenureMonths} months</strong>
                  </div>
                  <p className="review-note">
                    Frontend validation only. This form has not saved an application to SQL Server.
                  </p>
                </div>
              )}
            </div>
          ) : activePage === "Decision Engine" ? (
            <div className="decision-layout">
              <div className="panel decision-input">
                <div className="form-heading">
                  <div>
                    <h2>Eligibility Evaluation</h2>
                    <p>Evaluate an existing loan application.</p>
                  </div>
                  <span className="step-tag">DECISION ENGINE</span>
                </div>

                <label className="field">
                  Loan Application ID
                  <input type="number" min="1" value={applicationId} onChange={e => { setApplicationId(e.target.value); setDecision(null); setError(""); }} />
                </label>

                <div className="decision-info">
                  <strong>Evaluation checks</strong>
                  <span>✓ Minimum monthly income</span>
                  <span>✓ Minimum credit score</span>
                  <span>✓ FOIR threshold</span>
                  <span>✓ Loan-to-income multiplier</span>
                  <span>✓ Risk classification</span>
                </div>

                {error && <div className="form-error">{error}</div>}

                <button className="primary-button evaluate-button" onClick={evaluateApplication} disabled={loading}>
                  {loading ? "Evaluating..." : "Evaluate Eligibility →"}
                </button>
              </div>

              <div className="panel decision-result">
                <div className="result-header">
                  <div><h2>Decision Result</h2><p>Live backend evaluation</p></div>
                  <span className="result-symbol">◈</span>
                </div>

                {!decision ? (
                  <div className="empty-result">
                    <div>⌁</div>
                    <strong>No evaluation yet</strong>
                    <span>Enter an application ID and run an evaluation.</span>
                  </div>
                ) : (
                  <>
                    <div className="decision-status">
                      <span className="status-dot"></span>
                      {decision.eligible ? "ELIGIBLE" : "NOT ELIGIBLE"}
                    </div>

                    <div className="risk-box">
                      <span>RISK CATEGORY</span>
                      <strong className={(decision.riskCategory || "HIGH").toLowerCase()}>
                        {decision.riskCategory}
                      </strong>
                    </div>

                    <div className="metric-grid">
                      <div>
                        <span>FOIR Ratio</span>
                        <strong>{ratio(decision.foirRatio)}</strong>
                      </div>
                      <div>
                        <span>Loan / Income</span>
                        <strong>{Number(decision.loanToMonthlyIncomeRatio || 0).toFixed(2)}x</strong>
                      </div>
                    </div>

                    <div className="reason-box">
                      <span>DECISION REASON</span>
                      <p>{decision.decisionReason}</p>
                    </div>
                  </>
                )}
              </div>

              <div className="panel decision-note">
                <strong>Evaluation methodology</strong>
                <p>The backend evaluates income, credit score, FOIR and loan-to-monthly-income ratio using active eligibility rules.</p>
              </div>
            </div>
          ) : activePage === "Approval Workflow" ? (
            <div className="workflow-layout">
              <div className="panel workflow-control">
                <div className="form-heading">
                  <div><h2>Approval Control</h2><p>Manage the backend approval process.</p></div>
                  <span className="step-tag">WORKFLOW</span>
                </div>

                <label className="field">
                  Loan Application ID
                  <input type="number" min="1" value={applicationId} onChange={e => { setApplicationId(e.target.value); setWorkflowHistory([]); setWorkflowStarted(false); setError(""); }} />
                </label>

                <button className="primary-button evaluate-button" onClick={startWorkflow} disabled={loading}>
                  Start Approval Workflow →
                </button>

                <button className="secondary-button" onClick={loadWorkflow} disabled={loading}>
                  Refresh Approval History
                </button>

                {workflowStarted && currentPendingAction && (
                  <>
                    <div className="form-section-title">CURRENT APPROVAL ACTION</div>

                    <p>
                      Current stage: <strong>{currentPendingAction.stageName}</strong>
                    </p>
                    <p>
                      Required role: <strong>{currentPendingAction.requiredRole}</strong>
                    </p>

                    <label className="field">
                      Approver Username
                      <input value={approverUsername} onChange={e => setApproverUsername(e.target.value)} />
                    </label>

                    <label className="field workflow-field">
                      Approver Role
                      <select value={approverRole} onChange={e => setApproverRole(e.target.value)}>
                        <option value="CREDIT_OFFICER">Credit Officer</option>
                        <option value="MANAGER">Manager</option>
                        <option value="RISK_MANAGER">Risk Manager</option>
                      </select>
                    </label>

                    <label className="field workflow-field">
                      Decision
                      <select value={approvalDecision} onChange={e => setApprovalDecision(e.target.value)}>
                        <option value="APPROVE">Approve</option>
                        <option value="REJECT">Reject</option>
                      </select>
                    </label>

                    <label className="field workflow-field">
                      Comments
                      <textarea value={comments} onChange={e => setComments(e.target.value)} placeholder="Enter approval comments..." rows="3" />
                    </label>

                    <button className="primary-button evaluate-button" onClick={submitApproval} disabled={loading}>
                      Submit Backend Decision
                    </button>
                  </>
                )}

                {workflowStarted && !currentPendingAction && (
                  <p className="success-message">No pending approval action. The workflow may be completed.</p>
                )}

                {error && <div className="form-error">{error}</div>}
              </div>

              <div className="panel workflow-history">
                <div className="result-header">
                  <div><h2>Approval History</h2><p>Live backend workflow records</p></div>
                  <span className="result-symbol">⇄</span>
                </div>

                {workflowHistory.length === 0 ? (
                  <div className="empty-result">
                    <div>◷</div>
                    <strong>No workflow records loaded</strong>
                    <span>Start the workflow or refresh approval history.</span>
                  </div>
                ) : (
                  <div className="timeline">
                    {workflowHistory.map((item, index) => (
                      <div className="timeline-item" key={item.approvalActionId || index}>
                        <div className="timeline-marker">{item.stageOrder || index + 1}</div>
                        <div className="timeline-content">
                          <div className="timeline-title">
                            <strong>{item.stageName}</strong>
                            <span className={`stage-status ${(item.approvalStatus || "PENDING").toLowerCase()}`}>
                              {item.approvalStatus}
                            </span>
                          </div>
                          <p>Required role: {item.requiredRole}</p>
                          <p>Approver: {item.approverUsername || "Pending"}</p>
                          <p>{item.comments || "No comments"}</p>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="panel decision-note">
                <strong>Security note</strong>
                <p>The current demo API accepts the approver role from the request. Production authorization must derive roles from authenticated server-side user accounts.</p>
              </div>
            </div>
          ) : activePage === "Repayment Schedule" || activePage === "Payment Tracking" ? (
            <div className="repayment-layout">
              <div className="panel repayment-control">
                <div className="form-heading">
                  <div>
                    <h2>{activePage === "Repayment Schedule" ? "EMI Schedule" : "Record EMI Payment"}</h2>
                    <p>Load and manage backend repayment records.</p>
                  </div>
                  <span className="step-tag">REPAYMENT</span>
                </div>

                <label className="field">
                  Loan Application ID
                  <input type="number" min="1" value={applicationId} onChange={e => { setApplicationId(e.target.value); setSchedule([]); setPaymentMessage(""); setError(""); }} />
                </label>

                <button className="primary-button evaluate-button" onClick={loadRepaymentSchedule} disabled={loading}>
                  {loading ? "Loading..." : "Load Backend Schedule"}
                </button>

                {schedule.length > 0 && (
                  <>
                    <div className="form-section-title">RECORD PAYMENT</div>

                    <label className="field">
                      Installment Number
                      <select
                        value={selectedInstallment}
                        onChange={e => {
                          const value = e.target.value;
                          setSelectedInstallment(value);
                          const selected = schedule.find(row => Number(row.installmentNumber) === Number(value));
                          if (selected) setPaymentAmount(String(selected.emiAmount));
                          setError("");
                        }}
                      >
                        {schedule.map(row => (
                          <option key={row.installmentNumber} value={row.installmentNumber}>
                            {row.installmentNumber} — ₹{money(row.emiAmount)} ({row.paymentStatus})
                          </option>
                        ))}
                      </select>
                    </label>

                    <label className="field workflow-field">
                      Payment Amount (₹)
                      <input type="number" step="0.01" value={paymentAmount} onChange={e => setPaymentAmount(e.target.value)} />
                    </label>

                    <label className="field workflow-field">
                      Paid By
                      <input value={paidBy} onChange={e => setPaidBy(e.target.value)} />
                    </label>

                    <button className="primary-button evaluate-button" onClick={recordPayment} disabled={loading}>
                      {loading ? "Processing..." : "Record Backend Payment"}
                    </button>
                  </>
                )}

                {error && <div className="form-error">{error}</div>}
                {paymentMessage && <div className="success-message payment-message">{paymentMessage}</div>}
              </div>

              <div className="repayment-summary">
                <div className="panel repayment-stat">
                  <span>TOTAL INSTALLMENTS</span>
                  <strong>{schedule.length || "—"}</strong>
                </div>
                <div className="panel repayment-stat">
                  <span>PAID AMOUNT</span>
                  <strong>₹{money(totalPaid)}</strong>
                </div>
                <div className="panel repayment-stat">
                  <span>PENDING AMOUNT</span>
                  <strong>₹{money(totalPending)}</strong>
                </div>
              </div>

              <div className="panel schedule-panel">
                <div className="result-header">
                  <div><h2>Repayment Installments</h2><p>Backend principal and interest breakdown</p></div>
                  <span className="result-symbol">▥</span>
                </div>

                {schedule.length === 0 ? (
                  <div className="empty-result">
                    <div>▤</div>
                    <strong>No schedule loaded</strong>
                    <span>Enter an application ID and load its backend schedule.</span>
                  </div>
                ) : (
                  <div className="table-scroll">
                    <table className="schedule-table">
                      <thead>
                        <tr>
                          <th>No.</th><th>Due Date</th><th>EMI</th>
                          <th>Principal</th><th>Interest</th>
                          <th>Closing Balance</th><th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {schedule.map(row => (
                          <tr key={row.scheduleId || row.installmentNumber}>
                            <td>{row.installmentNumber}</td>
                            <td>{row.dueDate}</td>
                            <td>₹{money(row.emiAmount)}</td>
                            <td>₹{money(row.principalAmount)}</td>
                            <td>₹{money(row.interestAmount)}</td>
                            <td>₹{money(row.closingBalance)}</td>
                            <td>
                              <span className={`stage-status ${row.paymentStatus === "PAID" ? "approve" : "pending"}`}>
                                {row.paymentStatus}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              <div className="panel decision-note">
                <strong>Payment information</strong>
                <p>This operation records a payment status in the LDE database. It does not initiate a bank transfer or payment gateway transaction.</p>
              </div>
            </div>
          ) : activePage === "Dashboard" ? (
            <div className="panel placeholder-panel">
              <div className="placeholder-icon">▦</div>
              <h2>Loan Decisioning Dashboard</h2>
              <p>Use the navigation to evaluate applications, manage approvals and track EMI repayments.</p>
              <button className="primary-button" onClick={() => setActivePage("Decision Engine")}>
                Open Decision Engine
              </button>
            </div>
          ) : (
            <div className="panel placeholder-panel">
              <div className="placeholder-icon">◷</div>
              <h2>{activePage}</h2>
              <p>
                The audit retrieval API has not yet been verified. Audit records are currently stored by the backend.
              </p>
              <button className="primary-button" onClick={() => setActivePage("Approval Workflow")}>
                Open Approval Workflow
              </button>
            </div>
          )}

          <footer className="page-footer">
            <span>© 2026 LDE — Loan Decisioning Engine</span>
            <span>Secure Decisioning Platform <i className="status-dot"></i></span>
          </footer>
        </div>
      </main>
    </div>
  );
}

export default App;

