/*
 * Do not remove or alter the notices in this preamble.
 *
 * This software is owned by Worldline and may not be be altered, copied, reproduced, republished, uploaded, posted, transmitted or distributed in any way, without the prior written consent of Worldline.
 *
 * Copyright © 2026 Worldline and/or its affiliates.
 *
 * All rights reserved. License grant and user rights and obligations according to the applicable license agreement.
 *
 * Please contact Worldline for questions regarding license and user rights.
 */

package com.onlinepayments.client.kotlin.exampleapp.xml.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.onlinepayments.client.kotlin.exampleapp.common.PaymentSharedViewModel
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Constants
import com.onlinepayments.client.kotlin.exampleapp.common.utils.PaymentScreen
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Status
import com.onlinepayments.client.kotlin.exampleapp.common.utils.StringProvider
import com.onlinepayments.client.kotlin.exampleapp.xml.R
import com.onlinepayments.client.kotlin.exampleapp.xml.databinding.FragmentPaymentProductBinding
import com.onlinepayments.client.kotlin.exampleapp.xml.product.PaymentProductAdapter
import com.onlinepayments.sdk.client.android.domain.accountOnFile.AccountOnFile
import com.onlinepayments.sdk.client.android.domain.paymentProduct.BasicPaymentProduct
import com.onlinepayments.sdk.client.android.domain.paymentProduct.BasicPaymentProducts

class PaymentProductFragment : Fragment() {
    private var _binding: FragmentPaymentProductBinding? = null
    private val binding get() = _binding!!

    private val paymentSharedViewModel: PaymentSharedViewModel by activityViewModels()

    private val paymentProductAdapter by lazy {
        PaymentProductAdapter(
            ::onPaymentProductClicked,
            ::onSavedPaymentProductClicked
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvPaymentProductItems.adapter = paymentProductAdapter
        observePaymentSharedViewModel()
    }

    override fun onResume() {
        super.onResume()
        paymentSharedViewModel.activePaymentScreen.value = PaymentScreen.PRODUCT
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observePaymentSharedViewModel() {
        paymentSharedViewModel.paymentProductsStatus.observe(viewLifecycleOwner) { paymentProductsStatus ->
            if (paymentProductsStatus is Status.Success) {
                val paymentProducts = mutableListOf<Any>()
                val basicPaymentProducts = paymentProductsStatus.data as BasicPaymentProducts
                if (basicPaymentProducts.accountsOnFile.isNotEmpty()) {
                    paymentProducts.add(
                        StringProvider.retrieveString(
                            "paymentProductSelection_accountsOnFileTitle",
                            requireContext()
                        )
                    )
                    paymentProducts.addAll(basicPaymentProducts.accountsOnFile)
                    paymentProducts.add(
                        StringProvider.retrieveString(
                            "paymentProductSelection_paymentProductsTitle",
                            requireContext()
                        )
                    )
                }
                paymentProducts.addAll(basicPaymentProducts.paymentProducts)
                paymentProductAdapter.paymentProducts = paymentProducts.toList()
            }
        }
    }

    private fun onPaymentProductClicked(basicPaymentProduct: BasicPaymentProduct) {
        paymentSharedViewModel.selectedPaymentProduct = basicPaymentProduct
        when (basicPaymentProduct) {
            else -> {
                when {
                    basicPaymentProduct.paymentMethod.equals(
                        Constants.PAYMENT_METHOD_CARD,
                        ignoreCase = true
                    ) -> {
                        findNavController().navigate(PaymentProductFragmentDirections.navigateToPaymentCardFragment())
                    }

                    basicPaymentProduct.id?.equals(Constants.GOOGLE_PAY_PRODUCT_ID) == true -> {
                        findNavController().navigate(PaymentProductFragmentDirections.navigateToGooglePayFragment())
                    }

                    else -> {
                        showPaymentProductNotImplementedBottomSheetDialog()
                    }
                }
            }
        }
    }

    private fun onSavedPaymentProductClicked(accountOnFile: AccountOnFile) {
        paymentSharedViewModel.selectedPaymentProduct = accountOnFile
        findNavController().navigate(PaymentProductFragmentDirections.navigateToPaymentCardFragment())
    }

    private fun showPaymentProductNotImplementedBottomSheetDialog() {
        BottomSheetDialog(requireContext()).apply {
            setContentView(R.layout.bottomsheet_information)
            findViewById<TextView>(R.id.tvInformationText)?.apply {
                text = StringProvider.retrieveString("errors.productUnavailable", requireContext())
            }
        }.show()
    }
}
