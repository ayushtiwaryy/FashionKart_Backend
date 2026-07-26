# Backend fixes applied

- Removed the SellerReport bean-injection problem from OrderController (already fixed in uploaded source).
- Implemented wishlist add/remove logic instead of returning null.
- Implemented seller account-status update instead of returning null.
- Added the missing AdminController PATCH mapping.
- Fixed bank account number being written into account-holder field.
- Fixed cart discount percentage calculation.
- Fixed PaymentServiceImpl repository dependency injection.
- Associated PaymentOrder with its User.
- Added payment ownership validation.
- Fixed payment endpoint returning success when payment actually failed.
- Fixed Stripe cancel URL slash.
- Prevented repeated/delivered order cancellation from changing seller refund counters.
- Removed duplicate user lookup.
- Redacted credentials from the returned project copy.
- Added payment-key properties placeholders.

Note: Maven compilation could not be run in the sandbox because the uploaded Maven wrapper
needs to download Maven from the internet and Maven is not preinstalled here.
