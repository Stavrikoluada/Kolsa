package com.example.kolsa.presentation.ui.main

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kolsa.databinding.FragmentWorkoutListBinding
import com.example.kolsa.di.AppModule
import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.models.WorkoutType
import com.example.kolsa.presentation.common.UiState
import kotlinx.coroutines.launch

class WorkoutListFragment : Fragment() {

    private var _binding: FragmentWorkoutListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: WorkoutAdapter
    private lateinit var viewModel: WorkoutListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val getWorkoutsUseCase = AppModule.provideGetWorkoutsUseCase()
        val filterWorkoutsUseCase = AppModule.provideFilterWorkoutsUseCase()

        viewModel = WorkoutListViewModel(getWorkoutsUseCase, filterWorkoutsUseCase)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkoutListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchAndFilter()
        observeViewModel()
        setColorBars()
        binding.chipAll.isChecked = true
    }

    private fun setColorBars() {
        requireActivity().window.apply {
            statusBarColor = Color.WHITE
            navigationBarColor = Color.WHITE
        }
    }

    private fun setupRecyclerView() {
        adapter = WorkoutAdapter { workout ->
            (requireActivity() as MainActivity).navigateToPlayer(workout.id)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@WorkoutListFragment.adapter
        }
    }

    private fun setupSearchAndFilter() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })

        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedType = when {
                checkedIds.contains(binding.chipTraining.id) -> WorkoutType.TRAINING
                checkedIds.contains(binding.chipLive.id) -> WorkoutType.LIVE
                checkedIds.contains(binding.chipComplex.id) -> WorkoutType.COMPLEX
                else -> null
            }
            viewModel.setFilterType(selectedType)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.workoutsState.collect { state ->
                when (state) {
                    is UiState.Loading -> showLoading()
                    is UiState.Success -> showWorkouts(state.data)
                    is UiState.Error -> showError(state.message)
                    is UiState.Empty -> showEmpty()
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
        binding.errorText.visibility = View.GONE
        binding.emptyText.visibility = View.GONE
    }

    private fun showWorkouts(workouts: List<Workout>) {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
        binding.errorText.visibility = View.GONE
        binding.emptyText.visibility = View.GONE
        adapter.submitList(workouts)
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.GONE
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
        binding.emptyText.visibility = View.GONE
    }

    private fun showEmpty() {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.GONE
        binding.errorText.visibility = View.GONE
        binding.emptyText.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = WorkoutListFragment()
    }
}