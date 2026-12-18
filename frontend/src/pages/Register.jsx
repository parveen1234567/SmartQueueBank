
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import { errorMessage } from '../api/axios';
import { homePathFor, useAuth } from '../context/AuthContext';

import AlertMessage from '../components/AlertMessage';

const PASSWORD_RULE =
  /^(?=.*[A-Za-z])(?=.*\d).{8,64}$/;

export default function Register() {

  const {
    sendRegistrationOtp,
    verifyRegistrationOtp
  } = useAuth();

  const navigate = useNavigate();

  const [step, setStep] = useState(1);

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirm: ''
  });

  const [otp, setOtp] = useState('');

  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [success, setSuccess] = useState('');

  const [loading, setLoading] = useState(false);

  const change = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  // Validate registration details
  const validate = () => {

    const e = {};

    if (!form.fullName.trim()) {
      e.fullName = 'Full name is required';
    }

    if (!/^\S+@\S+\.\S+$/.test(form.email)) {
      e.email = 'Enter a valid email address';
    }

    if (
      form.phone &&
      !/^[0-9+\- ]{7,15}$/.test(form.phone)
    ) {
      e.phone = 'Enter a valid phone number';
    }

    if (!PASSWORD_RULE.test(form.password)) {
      e.password =
        'At least 8 characters with a letter and a digit';
    }

    if (form.confirm !== form.password) {
      e.confirm = 'Passwords do not match';
    }

    setErrors(e);

    return Object.keys(e).length === 0;
  };

  // STEP 1: Send OTP
  const submit = async (e) => {

    e.preventDefault();

    setServerError('');
    setSuccess('');

    if (!validate()) return;

    setLoading(true);

    try {

      await sendRegistrationOtp({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        password: form.password
      });

      setStep(2);

      setSuccess(
        'OTP sent successfully. Please check your email.'
      );

    } catch (err) {

      setServerError(errorMessage(err));

    } finally {

      setLoading(false);
    }
  };

  // STEP 2: Verify OTP
  const verifyOtp = async (e) => {

    e.preventDefault();

    setServerError('');
    setSuccess('');

    if (!/^[0-9]{6}$/.test(otp)) {

      setServerError(
        'Please enter a valid 6-digit OTP'
      );

      return;
    }

    setLoading(true);

    try {

      const profile = await verifyRegistrationOtp(
        form.email.trim(),
        otp
      );

      navigate(homePathFor(profile.role));

    } catch (err) {

      setServerError(errorMessage(err));

    } finally {

      setLoading(false);
    }
  };

  const field = (
    name,
    label,
    type = 'text'
  ) => (

    <div className="mb-3">

      <label
        className="form-label"
        htmlFor={name}
      >
        {label}
      </label>

      <input
        id={name}
        name={name}
        type={type}
        value={form[name]}
        onChange={change}
        className={`form-control ${
          errors[name] ? 'is-invalid' : ''
        }`}
      />

      {errors[name] && (
        <div className="invalid-feedback">
          {errors[name]}
        </div>
      )}

    </div>
  );

  return (

    <div
      className="container py-5"
      style={{ maxWidth: 520 }}
    >

      <div className="sq-card p-4">

        {step === 1 ? (

          <>
            <h3 className="page-title">
              Create your account
            </h3>

            <p className="page-sub">
              Register as a customer to get digital tokens.
            </p>

            <AlertMessage
              message={serverError}
              onClose={() => setServerError('')}
            />

            <form onSubmit={submit} noValidate>

              {field('fullName', 'Full name')}

              {field('email', 'Email', 'email')}

              {field('phone', 'Phone (optional)', 'tel')}

              {field('password', 'Password', 'password')}

              {field('confirm', 'Confirm password', 'password')}

              <button
                className="btn btn-primary w-100"
                disabled={loading}
              >
                {loading
                  ? 'Sending OTP...'
                  : 'Register'}
              </button>

            </form>

          </>

        ) : (

          <>

            <h3 className="page-title">
              Verify Your Email
            </h3>

            <p className="page-sub">
              We have sent a 6-digit OTP to:
              <strong> {form.email}</strong>
            </p>

            <AlertMessage
              message={serverError}
              onClose={() => setServerError('')}
            />

            {success && (
              <div className="alert alert-success">
                {success}
              </div>
            )}

            <form onSubmit={verifyOtp}>

              <div className="mb-3">

                <label
                  className="form-label"
                  htmlFor="otp"
                >
                  Enter OTP
                </label>

                <input
                  id="otp"
                  type="text"
                  inputMode="numeric"
                  maxLength="6"
                  className="form-control text-center"
                  placeholder="Enter 6-digit OTP"
                  value={otp}
                  onChange={(e) =>
                    setOtp(
                      e.target.value
                        .replace(/\D/g, '')
                        .slice(0, 6)
                    )
                  }
                />

              </div>

              <button
                type="submit"
                className="btn btn-primary w-100"
                disabled={loading}
              >
                {loading
                  ? 'Verifying...'
                  : 'Verify OTP & Create Account'}
              </button>

              <button
                type="button"
                className="btn btn-outline-secondary w-100 mt-2"
                onClick={() => {
                  setStep(1);
                  setOtp('');
                  setServerError('');
                  setSuccess('');
                }}
                disabled={loading}
              >
                Back to Registration
              </button>

            </form>

          </>

        )}

        <div className="text-center mt-3">
          Already registered?{' '}
          <Link to="/login">Login</Link>
        </div>

      </div>

    </div>
  );
}
