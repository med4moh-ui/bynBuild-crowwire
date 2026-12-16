package com.crowwire.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object ProjectsRoute
@Serializable object WizardRoute
@Serializable data class EditorRoute(val projectId: String)
@Serializable data class FlowRoute(val projectId: String)
@Serializable data class PreviewRoute(val projectId: String)
@Serializable data class ExportRoute(val projectId: String)
